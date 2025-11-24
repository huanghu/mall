package com.macro.mall.model;

import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class OmsOrderRollbackRecord implements Serializable {
    private Long id;

    @ApiModelProperty("订单ID")
    private Long orderId;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("会员ID")
    private Long memberId;

    @ApiModelProperty("回滚操作类型：0->取消订单回滚；1->退款回滚；2->退货回滚；3->其他")
    private Integer rollbackType;

    @ApiModelProperty("回滚状态：0->待处理；1->处理中；2->处理成功；3->处理失败；4->已取消")
    private Integer status;

    @ApiModelProperty("回滚原因")
    private String reason;

    @ApiModelProperty("原订单状态")
    private Integer originalOrderStatus;

    @ApiModelProperty("回滚目标状态")
    private Integer targetOrderStatus;

    @ApiModelProperty("回滚金额")
    private BigDecimal rollbackAmount;

    @ApiModelProperty("原使用优惠券ID")
    private Long originalCouponId;

    @ApiModelProperty("原使用积分")
    private Integer originalUseIntegration;

    @ApiModelProperty("原获得积分")
    private Integer originalGainIntegration;

    @ApiModelProperty("原获得成长值")
    private Integer originalGainGrowth;

    @ApiModelProperty("回滚库存数量")
    private Integer rollbackStockQuantity;

    @ApiModelProperty("回滚前库存数量")
    private Integer stockBeforeRollback;

    @ApiModelProperty("回滚后库存数量")
    private Integer stockAfterRollback;

    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("操作人ID")
    private Long operatorId;

    @ApiModelProperty("操作时间")
    private Date operationTime;

    @ApiModelProperty("处理结果描述")
    private String resultDescription;

    @ApiModelProperty("重试次数")
    private Integer retryCount;

    @ApiModelProperty("下次重试时间")
    private Date nextRetryTime;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;

    private static final long serialVersionUID = 1L;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Integer getRollbackType() {
        return rollbackType;
    }

    public void setRollbackType(Integer rollbackType) {
        this.rollbackType = rollbackType;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getOriginalOrderStatus() {
        return originalOrderStatus;
    }

    public void setOriginalOrderStatus(Integer originalOrderStatus) {
        this.originalOrderStatus = originalOrderStatus;
    }

    public Integer getTargetOrderStatus() {
        return targetOrderStatus;
    }

    public void setTargetOrderStatus(Integer targetOrderStatus) {
        this.targetOrderStatus = targetOrderStatus;
    }

    public BigDecimal getRollbackAmount() {
        return rollbackAmount;
    }

    public void setRollbackAmount(BigDecimal rollbackAmount) {
        this.rollbackAmount = rollbackAmount;
    }

    public Long getOriginalCouponId() {
        return originalCouponId;
    }

    public void setOriginalCouponId(Long originalCouponId) {
        this.originalCouponId = originalCouponId;
    }

    public Integer getOriginalUseIntegration() {
        return originalUseIntegration;
    }

    public void setOriginalUseIntegration(Integer originalUseIntegration) {
        this.originalUseIntegration = originalUseIntegration;
    }

    public Integer getOriginalGainIntegration() {
        return originalGainIntegration;
    }

    public void setOriginalGainIntegration(Integer originalGainIntegration) {
        this.originalGainIntegration = originalGainIntegration;
    }

    public Integer getOriginalGainGrowth() {
        return originalGainGrowth;
    }

    public void setOriginalGainGrowth(Integer originalGainGrowth) {
        this.originalGainGrowth = originalGainGrowth;
    }

    public Integer getRollbackStockQuantity() {
        return rollbackStockQuantity;
    }

    public void setRollbackStockQuantity(Integer rollbackStockQuantity) {
        this.rollbackStockQuantity = rollbackStockQuantity;
    }

    public Integer getStockBeforeRollback() {
        return stockBeforeRollback;
    }

    public void setStockBeforeRollback(Integer stockBeforeRollback) {
        this.stockBeforeRollback = stockBeforeRollback;
    }

    public Integer getStockAfterRollback() {
        return stockAfterRollback;
    }

    public void setStockAfterRollback(Integer stockAfterRollback) {
        this.stockAfterRollback = stockAfterRollback;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public Date getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(Date operationTime) {
        this.operationTime = operationTime;
    }

    public String getResultDescription() {
        return resultDescription;
    }

    public void setResultDescription(String resultDescription) {
        this.resultDescription = resultDescription;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public Date getNextRetryTime() {
        return nextRetryTime;
    }

    public void setNextRetryTime(Date nextRetryTime) {
        this.nextRetryTime = nextRetryTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=");
        sb.append(id);
        sb.append(", orderId=");
        sb.append(orderId);
        sb.append(", orderSn=");
        sb.append(orderSn);
        sb.append(", memberId=");
        sb.append(memberId);
        sb.append(", rollbackType=");
        sb.append(rollbackType);
        sb.append(", status=");
        sb.append(status);
        sb.append(", reason=");
        sb.append(reason);
        sb.append(", originalOrderStatus=");
        sb.append(originalOrderStatus);
        sb.append(", targetOrderStatus=");
        sb.append(targetOrderStatus);
        sb.append(", rollbackAmount=");
        sb.append(rollbackAmount);
        sb.append(", originalCouponId=");
        sb.append(originalCouponId);
        sb.append(", originalUseIntegration=");
        sb.append(originalUseIntegration);
        sb.append(", originalGainIntegration=");
        sb.append(originalGainIntegration);
        sb.append(", originalGainGrowth=");
        sb.append(originalGainGrowth);
        sb.append(", rollbackStockQuantity=");
        sb.append(rollbackStockQuantity);
        sb.append(", stockBeforeRollback=");
        sb.append(stockBeforeRollback);
        sb.append(", stockAfterRollback=");
        sb.append(stockAfterRollback);
        sb.append(", operator=");
        sb.append(operator);
        sb.append(", operatorId=");
        sb.append(operatorId);
        sb.append(", operationTime=");
        sb.append(operationTime);
        sb.append(", resultDescription=");
        sb.append(resultDescription);
        sb.append(", retryCount=");
        sb.append(retryCount);
        sb.append(", nextRetryTime=");
        sb.append(nextRetryTime);
        sb.append(", createTime=");
        sb.append(createTime);
        sb.append(", updateTime=");
        sb.append(updateTime);
        sb.append(", serialVersionUID=");
        sb.append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }
}