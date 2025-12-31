package com.food.domain.dto;

import lombok.Data;

@Data
public class OrderPageQueryDTO {
    private int page = 1;

    private int pageSize = 10;

    private Integer userId;

    private String status = null;
}
