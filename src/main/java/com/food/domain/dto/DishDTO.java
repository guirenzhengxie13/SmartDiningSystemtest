package com.food.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class DishDTO implements Serializable {

    private Integer dishId;

    private  String dishName;

    private String description;

    private BigDecimal price;

    private BigDecimal rating;

    private String imageUrl;
}
