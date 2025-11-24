package com.macro.mall.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 订单回滚参数
 * Created by macro on 2024/5/20.
 */
@Getter
@Setter
public class OmsOrderRollbackParam {
    @ApiModelProperty("订单ID")
    private Long orderId;

    @ApiModelProperty("回滚操作类型：0->取消订单回滚；1->退款回滚；2->退货回滚；3->其他")
    private Integer rollbackType;

    @ApiModelProperty("回滚原因")
    private String reason;

    @ApiModelProperty("回滚目标状态")
    private Integer targetOrderStatus;

    @ApiModelProperty("回滚金额")
    private BigDecimal rollbackAmount;

    @ApiModelProperty("回滚库存数量")
    private Integer rollbackStockQuantity;

    @ApiModelProperty("是否自动重试：0->不重试；1->重试")
    private Integer autoRetry;

    @ApiModelProperty("最大重试次数")
    private Integer maxRetryCount;
}