package com.macro.mall.service;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.dto.OmsOrderRollbackParam;
import com.macro.mall.model.OmsOrderRollbackRecord;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 订单回滚记录管理Service
 * Created by macro on 2024/5/20.
 */
public interface OmsOrderRollbackRecordService {
    /**
     * 创建订单回滚记录
     */
    @Transactional
    CommonResult<Long> create(OmsOrderRollbackParam param, String operator, Long operatorId);

    /**
     * 根据ID获取订单回滚记录
     */
    OmsOrderRollbackRecord getItem(Long id);

    /**
     * 根据订单ID获取订单回滚记录
     */
    List<OmsOrderRollbackRecord> getByOrderId(Long orderId);

    /**
     * 更新订单回滚记录状态
     */
    int updateStatus(Long id, Integer status, String resultDescription);

    /**
     * 更新订单回滚记录的重试信息
     */
    int updateRetryInfo(Long id, Integer retryCount, java.util.Date nextRetryTime);

    /**
     * 更新订单回滚记录的处理结果
     */
    int updateProcessResult(Long id, Integer status, String resultDescription,
                           Integer stockAfterRollback, java.util.Date operationTime,
                           String operator, Long operatorId);

    /**
     * 获取需要重试的订单回滚记录
     */
    List<OmsOrderRollbackRecord> getRetryRecords();

    /**
     * 分页查询订单回滚记录
     */
    List<OmsOrderRollbackRecord> list(String orderSn, Integer status, Integer rollbackType,
                                     java.util.Date startTime, java.util.Date endTime,
                                     Integer pageSize, Integer pageNum);

    /**
     * 手动触发订单回滚处理
     */
    CommonResult processRollback(Long id, String operator, Long operatorId);

    /**
     * 取消订单回滚记录
     */
    CommonResult cancelRollback(Long id, String operator, Long operatorId);

    /**
     * 批量删除订单回滚记录
     */
    int delete(List<Long> ids);
}