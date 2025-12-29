package com.food.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO implements Serializable {



    @TableField("user_id")
    private Integer userId;


    @TableField("contact_phone")
    private String contactPhone;

    @TableField("delivery_address")
    private String deliveryAddress;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("note")
    private String note;

    private List<OrderDishDTO> orderDishes;
}
