package com.food.domain.vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private UserVO user;
}
