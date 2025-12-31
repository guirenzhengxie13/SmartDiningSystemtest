package com.food.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class DishVO implements Serializable {
    private Integer dishId;

    private String dishName;

    private String description;

    private Integer monthlySales;

    private BigDecimal rating;

    private BigDecimal price;

    private String imageUrl;
}
