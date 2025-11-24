package com.macro.mall.dao;

import com.macro.mall.model.OmsOrderRollbackRecord;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 订单回滚记录自定义Dao
 * Created by macro on 2024/5/20.
 */
@Repository
public interface OmsOrderRollbackRecordDao {
    /**
     * 插入订单回滚记录
     */
    int insert(OmsOrderRollbackRecord record);

    /**
     * 批量插入订单回滚记录
     */
    int insertList(@Param("list") List<OmsOrderRollbackRecord> list);

    /**
     * 根据ID获取订单回滚记录
     */
    OmsOrderRollbackRecord getById(@Param("id") Long id);

    /**
     * 根据订单ID获取订单回滚记录
     */
    List<OmsOrderRollbackRecord> getByOrderId(@Param("orderId") Long orderId);

    /**
     * 更新订单回滚记录状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("resultDescription") String resultDescription);

    /**
     * 更新订单回滚记录的重试信息
     */
    int updateRetryInfo(@Param("id") Long id, @Param("retryCount") Integer retryCount, @Param("nextRetryTime") java.util.Date nextRetryTime);

    /**
     * 更新订单回滚记录的处理结果
     */
    int updateProcessResult(@Param("id") Long id, @Param("status") Integer status, @Param("resultDescription") String resultDescription,
                           @Param("stockAfterRollback") Integer stockAfterRollback, @Param("operationTime") java.util.Date operationTime,
                           @Param("operator") String operator, @Param("operatorId") Long operatorId);

    /**
     * 获取需要重试的订单回滚记录
     */
    List<OmsOrderRollbackRecord> getRetryRecords();

    /**
     * 分页查询订单回滚记录
     */
    List<OmsOrderRollbackRecord> getList(@Param("orderSn") String orderSn, @Param("status") Integer status,
                                        @Param("rollbackType") Integer rollbackType, @Param("startTime") java.util.Date startTime,
                                        @Param("endTime") java.util.Date endTime, @Param("offset") Integer offset, @Param("limit") Integer limit);

    /**
     * 查询订单回滚记录总数
     */
    int count(@Param("orderSn") String orderSn, @Param("status") Integer status,
             @Param("rollbackType") Integer rollbackType, @Param("startTime") java.util.Date startTime,
             @Param("endTime") java.util.Date endTime);
}