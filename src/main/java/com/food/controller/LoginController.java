package com.food.controller;

import com.food.domain.dto.LoginDTO;
import com.food.domain.dto.RegisterDTO;
import com.food.domain.vo.LoginVO;
import com.food.result.Result;
import com.food.service.IAdminService;
import com.food.service.IUserService;
import com.food.service.LoginService;
import com.food.service.impl.LoginServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api("登录文档")
@RestController
@Slf4j
@RequestMapping("/api/auth")
public class LoginController {
    @Autowired
    private IAdminService iAdministratorService;
    @Autowired
    private IUserService iUserService;
    @Autowired
    private LoginService loginService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        return loginService.login(loginDTO);
    }

    @ApiOperation("注册")
    @PostMapping("/register")
    public Result register(@RequestBody RegisterDTO registerDTO) {
        log.info("用户注册{}",registerDTO);
        loginService.register(registerDTO);
        return Result.success();
    }
}
