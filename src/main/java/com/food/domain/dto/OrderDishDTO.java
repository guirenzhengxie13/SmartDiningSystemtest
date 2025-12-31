package com.food.domain.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class OrderDishDTO implements Serializable {

    private Integer dishId;          // 菜品ID

    private Integer quantity;        // 数量

    private BigDecimal price;        // 单价

}
