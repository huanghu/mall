package com.macro.mall.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 订单回滚状态枚举
 * Created by macro on 2024/5/20.
 */
@Getter
public enum OrderRollbackStatusEnum {
    /**
     * 待处理
     */
    PENDING(0, "待处理"),
    /**
     * 处理中
     */
    PROCESSING(1, "处理中"),
    /**
     * 处理成功
     */
    SUCCESS(2, "处理成功"),
    /**
     * 处理失败
     */
    FAIL(3, "处理失败"),
    /**
     * 已取消
     */
    CANCELED(4, "已取消");

    private final Integer value;
    private final String desc;

    OrderRollbackStatusEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    @JsonValue
    public Integer getValue() {
        return value;
    }

    public static OrderRollbackStatusEnum fromValue(Integer value) {
        for (OrderRollbackStatusEnum statusEnum : OrderRollbackStatusEnum.values()) {
            if (statusEnum.value.equals(value)) {
                return statusEnum;
            }
        }
        throw new IllegalArgumentException("Invalid OrderRollbackStatusEnum value: " + value);
    }
}