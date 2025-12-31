package com.food.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderDishVO {

    private String dishName;          // 菜品名称

    private Integer quantity;        // 数量

    private BigDecimal price;        // 单价
}
