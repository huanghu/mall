package com.macro.mall.service.impl;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.enums.OrderRollbackStatusEnum;
import com.macro.mall.dao.OmsOrderDao;
import com.macro.mall.dao.OmsOrderItemDao;
import com.macro.mall.dao.OmsOrderRollbackRecordDao;
import com.macro.mall.dto.OmsOrderRollbackParam;
import com.macro.mall.model.*;
import com.macro.mall.service.*;
import com.macro.mall.portal.component.RollbackOrderSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 订单回滚记录管理Service实现类
 * Created by macro on 2024/5/20.
 */
@Slf4j
@Service
public class OmsOrderRollbackRecordServiceImpl implements OmsOrderRollbackRecordService {
    @Autowired
    private OmsOrderRollbackRecordDao orderRollbackRecordDao;
    @Autowired
    private OmsOrderDao orderDao;
    @Autowired
    private OmsOrderItemDao orderItemDao;
    @Autowired
    private OmsOrderService orderService;
    @Autowired
    private UmsMemberService memberService;
    @Autowired
    private UmsMemberCouponService memberCouponService;
    @Autowired
    private PmsSkuStockService skuStockService;
    @Autowired
    private RollbackOrderSender rollbackOrderSender;
    @Value("${rollback.order.maxRetryCount}")
    private Integer maxRetryCount;
    @Value("${rollback.order.retryInterval}")
    private Long retryInterval;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Long> create(OmsOrderRollbackParam param, String operator, Long operatorId) {
        // 验证订单是否存在
        OmsOrder order = orderDao.getById(param.getOrderId());
        if (order == null) {
            return CommonResult.failed("订单不存在");
        }

        // 验证订单状态是否允许回滚
        if (!isOrderStatusAllowRollback(order.getStatus(), param.getTargetOrderStatus())) {
            return CommonResult.failed("订单状态不允许回滚");
        }

        // 创建回滚记录
        OmsOrderRollbackRecord record = new OmsOrderRollbackRecord();
        record.setOrderId(param.getOrderId());
        record.setOrderSn(order.getOrderSn());
        record.setMemberId(order.getMemberId());
        record.setRollbackType(param.getRollbackType());
        record.setStatus(OrderRollbackStatusEnum.PENDING.getValue());
        record.setReason(param.getReason());
        record.setOriginalOrderStatus(order.getStatus());
        record.setTargetOrderStatus(param.getTargetOrderStatus());
        record.setRollbackAmount(param.getRollbackAmount() != null ? param.getRollbackAmount() : order.getPayAmount());
        record.setOriginalCouponId(order.getCouponId());
        record.setOriginalUseIntegration(order.getUseIntegration());
        record.setOriginalGainIntegration(order.getIntegration());
        record.setOriginalGainGrowth(order.getGrowth());
        record.setRollbackStockQuantity(param.getRollbackStockQuantity());
        record.setOperator(operator);
        record.setOperatorId(operatorId);
        record.setRetryCount(0);

        // 设置重试时间
        if (param.getAutoRetry() != null && param.getAutoRetry() == 1) {
            Date nextRetryTime = new Date(System.currentTimeMillis() + retryInterval);
            record.setNextRetryTime(nextRetryTime);
        }

        // 插入回滚记录
        orderRollbackRecordDao.insert(record);

        // 发送回滚消息
        rollbackOrderSender.sendMessage(record.getId());

        return CommonResult.success(record.getId(), "订单回滚申请已提交");
    }

    @Override
    public OmsOrderRollbackRecord getItem(Long id) {
        return orderRollbackRecordDao.getById(id);
    }

    @Override
    public List<OmsOrderRollbackRecord> getByOrderId(Long orderId) {
        return orderRollbackRecordDao.getByOrderId(orderId);
    }

    @Override
    public int updateStatus(Long id, Integer status, String resultDescription) {
        return orderRollbackRecordDao.updateStatus(id, status, resultDescription);
    }

    @Override
    public int updateRetryInfo(Long id, Integer retryCount, Date nextRetryTime) {
        return orderRollbackRecordDao.updateRetryInfo(id, retryCount, nextRetryTime);
    }

    @Override
    public int updateProcessResult(Long id, Integer status, String resultDescription,
                                   Integer stockAfterRollback, Date operationTime,
                                   String operator, Long operatorId) {
        return orderRollbackRecordDao.updateProcessResult(id, status, resultDescription, stockAfterRollback,
                operationTime, operator, operatorId);
    }

    @Override
    public List<OmsOrderRollbackRecord> getRetryRecords() {
        return orderRollbackRecordDao.getRetryRecords();
    }

    @Override
    public List<OmsOrderRollbackRecord> list(String orderSn, Integer status, Integer rollbackType,
                                             Date startTime, Date endTime, Integer pageSize, Integer pageNum) {
        Integer offset = (pageNum - 1) * pageSize;
        return orderRollbackRecordDao.getList(orderSn, status, rollbackType, startTime, endTime, offset, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResult processRollback(Long id, String operator, Long operatorId) {
        OmsOrderRollbackRecord record = orderRollbackRecordDao.getById(id);
        if (record == null) {
            return CommonResult.failed("回滚记录不存在");
        }

        if (record.getStatus() != OrderRollbackStatusEnum.PENDING.getValue() &&
                record.getStatus() != OrderRollbackStatusEnum.FAIL.getValue()) {
            return CommonResult.failed("回滚记录状态不允许处理");
        }

        // 更新回滚记录状态为处理中
        orderRollbackRecordDao.updateStatus(id, OrderRollbackStatusEnum.PROCESSING.getValue(), "处理中...");

        try {
            // 执行具体的回滚逻辑
            boolean success = executeRollbackLogic(record);

            if (success) {
                // 更新回滚记录状态为成功
                orderRollbackRecordDao.updateProcessResult(id, OrderRollbackStatusEnum.SUCCESS.getValue(), "回滚成功",
                        record.getStockAfterRollback(), new Date(), operator, operatorId);
                return CommonResult.success("回滚成功");
            } else {
                // 更新回滚记录状态为失败
                orderRollbackRecordDao.updateProcessResult(id, OrderRollbackStatusEnum.FAIL.getValue(), "回滚失败",
                        null, new Date(), operator, operatorId);
                return CommonResult.failed("回滚失败");
            }
        } catch (Exception e) {
            log.error("Process order rollback failed, recordId: {}", id, e);
            // 更新回滚记录状态为失败
            orderRollbackRecordDao.updateProcessResult(id, OrderRollbackStatusEnum.FAIL.getValue(), "回滚失败：" + e.getMessage(),
                    null, new Date(), operator, operatorId);
            return CommonResult.failed("回滚失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResult cancelRollback(Long id, String operator, Long operatorId) {
        OmsOrderRollbackRecord record = orderRollbackRecordDao.getById(id);
        if (record == null) {
            return CommonResult.failed("回滚记录不存在");
        }

        if (record.getStatus() != OrderRollbackStatusEnum.PENDING.getValue()) {
            return CommonResult.failed("回滚记录状态不允许取消");
        }

        // 更新回滚记录状态为已取消
        orderRollbackRecordDao.updateStatus(id, OrderRollbackStatusEnum.CANCELED.getValue(), "已取消回滚申请");
        return CommonResult.success("已取消回滚申请");
    }

    @Override
    public int delete(List<Long> ids) {
        // 只能删除已完成或已取消的回滚记录
        for (Long id : ids) {
            OmsOrderRollbackRecord record = orderRollbackRecordDao.getById(id);
            if (record != null && (record.getStatus() == OrderRollbackStatusEnum.SUCCESS.getValue() ||
                    record.getStatus() == OrderRollbackStatusEnum.CANCELED.getValue())) {
                // TODO: 实现删除逻辑
            }
        }
        return ids.size();
    }

    /**
     * 执行具体的回滚逻辑
     */
    private boolean executeRollbackLogic(OmsOrderRollbackRecord record) throws Exception {
        OmsOrder order = orderDao.getById(record.getOrderId());
        if (order == null) {
            throw new Exception("订单不存在");
        }

        // 验证订单状态是否允许回滚
        if (!isOrderStatusAllowRollback(order.getStatus(), record.getTargetOrderStatus())) {
            throw new Exception("订单状态不允许回滚");
        }

        // 根据回滚类型执行不同的回滚逻辑
        switch (record.getRollbackType()) {
            case 0: // 取消订单回滚
                return rollbackCanceledOrder(record, order);
            case 1: // 退款回滚
                return rollbackRefundedOrder(record, order);
            case 2: // 退货回滚
                return rollbackReturnedOrder(record, order);
            default: // 其他回滚
                return rollbackOtherOrder(record, order);
        }
    }

    /**
     * 回滚已取消的订单
     */
    private boolean rollbackCanceledOrder(OmsOrderRollbackRecord record, OmsOrder order) throws Exception {
        // 1. 更新订单状态为目标状态
        order.setStatus(record.getTargetOrderStatus());
        order.setModifyTime(new Date());
        orderService.updateOrderStatus(order.getId(), order.getStatus());

        // 2. 恢复订单商品库存
        List<OmsOrderItem> orderItemList = orderItemDao.getByOrderId(order.getId());
        if (!CollectionUtils.isEmpty(orderItemList)) {
            for (OmsOrderItem orderItem : orderItemList) {
                // 这里应该调用库存服务来恢复库存
                // TODO: 实现库存恢复逻辑
                log.info("Restore stock for order item: {}, productSkuId: {}, quantity: {}",
                        orderItem.getId(), orderItem.getProductSkuId(), orderItem.getProductQuantity());
            }
        }

        // 3. 恢复优惠券使用状态
        if (order.getCouponId() != null) {
            // TODO: 实现优惠券恢复逻辑
            log.info("Restore coupon: {}, memberId: {}", order.getCouponId(), order.getMemberId());
        }

        // 4. 恢复使用的积分
        if (order.getUseIntegration() != null && order.getUseIntegration() > 0) {
            UmsMember member = memberService.getById(order.getMemberId());
            if (member != null) {
                memberService.updateIntegration(order.getMemberId(), member.getIntegration() + order.getUseIntegration());
            }
        }

        // 5. 扣除获得的积分和成长值
        if (order.getIntegration() != null && order.getIntegration() > 0) {
            UmsMember member = memberService.getById(order.getMemberId());
            if (member != null) {
                memberService.updateIntegration(order.getMemberId(), member.getIntegration() - order.getIntegration());
            }
        }

        if (order.getGrowth() != null && order.getGrowth() > 0) {
            UmsMember member = memberService.getById(order.getMemberId());
            if (member != null) {
                // TODO: 实现成长值扣除逻辑
                log.info("Deduct growth: {}, memberId: {}", order.getGrowth(), order.getMemberId());
            }
        }

        return true;
    }

    /**
     * 回滚已退款的订单
     */
    private boolean rollbackRefundedOrder(OmsOrderRollbackRecord record, OmsOrder order) throws Exception {
        // 1. 更新订单状态为目标状态
        order.setStatus(record.getTargetOrderStatus());
        order.setModifyTime(new Date());
        orderService.updateOrderStatus(order.getId(), order.getStatus());

        // 2. 恢复支付状态
        // TODO: 实现支付状态恢复逻辑
        log.info("Restore payment status for order: {}", order.getId());

        // 3. 恢复使用的积分
        if (order.getUseIntegration() != null && order.getUseIntegration() > 0) {
            UmsMember member = memberService.getById(order.getMemberId());
            if (member != null) {
                memberService.updateIntegration(order.getMemberId(), member.getIntegration() + order.getUseIntegration());
            }
        }

        return true;
    }

    /**
     * 回滚已退货的订单
     */
    private boolean rollbackReturnedOrder(OmsOrderRollbackRecord record, OmsOrder order) throws Exception {
        // 1. 更新订单状态为目标状态
        order.setStatus(record.getTargetOrderStatus());
        order.setModifyTime(new Date());
        orderService.updateOrderStatus(order.getId(), order.getStatus());

        // 2. 恢复订单商品库存
        List<OmsOrderItem> orderItemList = orderItemDao.getByOrderId(order.getId());
        if (!CollectionUtils.isEmpty(orderItemList)) {
            for (OmsOrderItem orderItem : orderItemList) {
                // 这里应该调用库存服务来恢复库存
                // TODO: 实现库存恢复逻辑
                log.info("Restore stock for order item: {}, productSkuId: {}, quantity: {}",
                        orderItem.getId(), orderItem.getProductSkuId(), orderItem.getProductQuantity());
            }
        }

        // 3. 恢复支付状态
        // TODO: 实现支付状态恢复逻辑
        log.info("Restore payment status for order: {}", order.getId());

        // 4. 恢复使用的积分
        if (order.getUseIntegration() != null && order.getUseIntegration() > 0) {
            UmsMember member = memberService.getById(order.getMemberId());
            if (member != null) {
                memberService.updateIntegration(order.getMemberId(), member.getIntegration() + order.getUseIntegration());
            }
        }

        return true;
    }

    /**
     * 回滚其他类型的订单
     */
    private boolean rollbackOtherOrder(OmsOrderRollbackRecord record, OmsOrder order) throws Exception {
        // 更新订单状态为目标状态
        order.setStatus(record.getTargetOrderStatus());
        order.setModifyTime(new Date());
        orderService.updateOrderStatus(order.getId(), order.getStatus());

        return true;
    }

    /**
     * 验证订单状态是否允许回滚
     */
    private boolean isOrderStatusAllowRollback(Integer currentStatus, Integer targetStatus) {
        // 订单状态：0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭；5->无效订单
        // 定义允许的状态转换
        Map<Integer, Set<Integer>> allowStatusTransitions = new HashMap<>();
        allowStatusTransitions.put(4, new HashSet<>(Arrays.asList(0, 1))); // 已关闭 -> 待付款、待发货
        allowStatusTransitions.put(3, new HashSet<>(Arrays.asList(2, 1))); // 已完成 -> 已发货、待发货
        allowStatusTransitions.put(2, new HashSet<>(Arrays.asList(1, 0))); // 已发货 -> 待发货、待付款
        allowStatusTransitions.put(5, new HashSet<>(Arrays.asList(0, 1))); // 无效订单 -> 待付款、待发货

        Set<Integer> targetStatuses = allowStatusTransitions.get(currentStatus);
        return targetStatuses != null && targetStatuses.contains(targetStatus);
    }
}
