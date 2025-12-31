package com.food.domain.vo;

import lombok.Data;

@Data
public class OrderIdVO {

    public Integer getOrderId() {
        return orderId;
    }
    private Integer orderId;
}
