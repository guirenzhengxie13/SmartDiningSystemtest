package com.food.domain.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username; // 用户名
    private String password; // 密码
    private String phone;
}
