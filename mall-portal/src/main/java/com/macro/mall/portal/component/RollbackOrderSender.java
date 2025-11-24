package com.macro.mall.portal.component;

import com.macro.mall.portal.domain.QueueEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 订单回滚消息发送者
 * Created by macro on 2024/5/20.
 */
@Component
public class RollbackOrderSender {
    private static Logger LOGGER = LoggerFactory.getLogger(RollbackOrderSender.class);

    @Autowired
    private AmqpTemplate amqpTemplate;

    /**
     * 发送订单回滚消息
     * @param rollbackRecordId 订单回滚记录ID
     */
    public void sendMessage(Long rollbackRecordId) {
        try {
            amqpTemplate.convertAndSend(QueueEnum.QUEUE_ORDER_ROLLBACK.getExchange(), QueueEnum.QUEUE_ORDER_ROLLBACK.getRouteKey(), rollbackRecordId);
            LOGGER.info("send order rollback message success, rollbackRecordId: {}", rollbackRecordId);
        } catch (Exception e) {
            LOGGER.error("send order rollback message failed, rollbackRecordId: {}", rollbackRecordId, e);
        }
    }

    /**
     * 发送延迟订单回滚消息
     * @param rollbackRecordId 订单回滚记录ID
     * @param delayTime 延迟时间(毫秒)
     */
    public void sendDelayMessage(Long rollbackRecordId, final long delayTime) {
        amqpTemplate.convertAndSend(QueueEnum.QUEUE_TTL_ORDER_ROLLBACK.getExchange(), QueueEnum.QUEUE_TTL_ORDER_ROLLBACK.getRouteKey(), rollbackRecordId, new MessagePostProcessor() {
            @Override
            public Message postProcessMessage(Message message) throws AmqpException {
                // 设置消息延迟时间
                message.getMessageProperties().setExpiration(String.valueOf(delayTime));
                return message;
            }
        });
        LOGGER.info("send delay order rollback message success, rollbackRecordId: {}, delayTime: {}", rollbackRecordId, delayTime);
    }
}
