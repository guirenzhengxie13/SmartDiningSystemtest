package com.food.domain.vo;

import com.food.domain.po.User;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Data
public class UserVO {
    private Object user;  // 改为Object类型以支持多态
    private Integer userId;
    private String userType;
    private String phone;
    // 初始化roles为非空列表（关键修复）
    private List<String> roles = new ArrayList<>();
    
    @ApiModelProperty("用户状态 0:禁用 1:启用")
    private Integer status;

    public List<String> getRoles() {
        return roles; // 现在保证返回非空列表
    }
}
