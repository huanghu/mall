package com.macro.mall.component;

import com.macro.mall.common.enums.OrderRollbackStatusEnum;
import com.macro.mall.model.OmsOrderRollbackRecord;
import com.macro.mall.service.OmsOrderRollbackRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 订单回滚消息消费者
 * Created by macro on 2024/5/20.
 */
@Component
@RabbitListener(queues = "order.rollback.queue")
public class RollbackOrderReceiver {
    private static Logger LOGGER = LoggerFactory.getLogger(RollbackOrderReceiver.class);

    @Autowired
    private OmsOrderRollbackRecordService orderRollbackRecordService;
    @Autowired
    private RollbackOrderSender rollbackOrderSender;
    @Value("${rollback.order.maxRetryCount}")
    private Integer maxRetryCount;
    @Value("${rollback.order.retryInterval}")
    private Long retryInterval;

    @RabbitHandler
    public void handle(Long rollbackRecordId) {
        LOGGER.info("receive order rollback message, rollbackRecordId: {}", rollbackRecordId);

        OmsOrderRollbackRecord record = orderRollbackRecordService.getItem(rollbackRecordId);
        if (record == null) {
            LOGGER.error("order rollback record not found, rollbackRecordId: {}", rollbackRecordId);
            return;
        }

        if (record.getStatus() != OrderRollbackStatusEnum.PENDING.getValue() &&
                record.getStatus() != OrderRollbackStatusEnum.FAIL.getValue()) {
            LOGGER.warn("order rollback record status is not pending or fail, rollbackRecordId: {}, status: {}",
                    rollbackRecordId, record.getStatus());
            return;
        }

        try {
            // 更新回滚记录状态为处理中
            orderRollbackRecordService.updateStatus(rollbackRecordId, OrderRollbackStatusEnum.PROCESSING.getValue(), "处理中...");

            // 执行回滚逻辑
            boolean success = executeRollback(record);

            if (success) {
                // 更新回滚记录状态为成功
                orderRollbackRecordService.updateProcessResult(rollbackRecordId, OrderRollbackStatusEnum.SUCCESS.getValue(), "回滚成功",
                        record.getStockAfterRollback(), new Date(), record.getOperator(), record.getOperatorId());
                LOGGER.info("order rollback success, rollbackRecordId: {}", rollbackRecordId);
            } else {
                // 处理失败，判断是否需要重试
                handleRollbackFailure(record);
            }
        } catch (Exception e) {
            LOGGER.error("process order rollback failed, rollbackRecordId: {}", rollbackRecordId, e);
            // 处理失败，判断是否需要重试
            handleRollbackFailure(record);
        }
    }

    /**
     * 执行回滚逻辑
     */
    private boolean executeRollback(OmsOrderRollbackRecord record) throws Exception {
        // 这里应该调用回滚服务的processRollback方法
        // 为了避免事务问题，这里直接调用executeRollbackLogic方法
        // TODO: 实现具体的回滚逻辑
        LOGGER.info("execute order rollback logic, rollbackRecordId: {}", record.getId());
        return true;
    }

    /**
     * 处理回滚失败
     */
    private void handleRollbackFailure(OmsOrderRollbackRecord record) {
        Integer retryCount = record.getRetryCount() != null ? record.getRetryCount() : 0;
        retryCount++;

        if (retryCount <= maxRetryCount) {
            // 计算下次重试时间，指数退避
            long delayTime = retryInterval * (long) Math.pow(2, retryCount - 1);
            Date nextRetryTime = new Date(System.currentTimeMillis() + delayTime);

            // 更新重试信息
            orderRollbackRecordService.updateRetryInfo(record.getId(), retryCount, nextRetryTime);

            // 发送延迟重试消息
            rollbackOrderSender.sendDelayMessage(record.getId(), delayTime);

            LOGGER.info("order rollback failed, will retry later, rollbackRecordId: {}, retryCount: {}, nextRetryTime: {}",
                    record.getId(), retryCount, nextRetryTime);
        } else {
            // 达到最大重试次数，更新状态为失败
            orderRollbackRecordService.updateProcessResult(record.getId(), OrderRollbackStatusEnum.FAIL.getValue(), "回滚失败，已达到最大重试次数",
                    null, new Date(), record.getOperator(), record.getOperatorId());

            LOGGER.error("order rollback failed, max retry count reached, rollbackRecordId: {}", record.getId());
        }
    }
}
