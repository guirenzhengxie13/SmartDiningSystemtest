package com.food.controller;


import com.food.domain.dto.UserUpdateDTO;
import com.food.domain.po.User;
import com.food.domain.vo.UserVO;
import com.food.result.Result;
import com.food.service.IAdminService;
import com.food.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
@RestController
@Slf4j
@RequestMapping("/api/user")
@Api(tags = "用户相关接口")
public class UserController {

    @Autowired
    private IAdminService adminService;
    @Autowired
    private IUserService userService;

    @PutMapping("/profile")
    @ApiOperation("修改用户数据")
    public Result<UserVO> updateProfile(@RequestBody UserUpdateDTO userDTO) {

        log.info("修改用户数据{}",userDTO);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserVO userVO = (UserVO) authentication.getPrincipal();

        String type = userVO.getUserType();
        Integer userId = userVO.getUserId();
        UserVO userVO1 = new UserVO();
        if(type.equals("ADMIN")){
            userVO1 = adminService.updateAdminProfile(userId,userDTO);
            List<String> roles = Arrays.asList("ROLE_ADMIN");
            userVO1.setRoles(roles);
        }
        else if(type.equals("USER")) {
            // 调用服务层根据ID更新用户信息
            userVO1 = userService.updateUserProfile(userId, userDTO);
            List<String> roles = Arrays.asList("ROLE_USER");
            userVO1.setRoles(roles);
        }
        log.info("返回{}",userVO1);
        return Result.success(userVO1);
    }

}
