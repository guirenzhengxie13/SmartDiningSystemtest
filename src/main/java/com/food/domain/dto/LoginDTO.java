package com.food.domain.dto;

import lombok.Data;

@Data
public class LoginDTO {
    private String userType;
    private String username; // 用户名
    private String password; // 密码
}
