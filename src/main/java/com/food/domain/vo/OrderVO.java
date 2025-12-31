package com.food.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Integer orderId;          // 订单ID

    private Integer userId;           //用户ID

    private String status;            // 订单状态（如"已下单"、"已完成"）

    private BigDecimal totalAmount;   // 订单总金额

    private LocalDateTime createTime; // 创建时间

    private String note;

    private List<OrderDishVO> orderDishVOList;
}
