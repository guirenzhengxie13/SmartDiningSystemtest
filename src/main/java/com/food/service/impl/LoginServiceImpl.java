package com.food.service.impl;

import com.food.domain.dto.LoginDTO;
import com.food.domain.dto.RegisterDTO;
import com.food.domain.po.Admin;
import com.food.domain.po.User;
import com.food.domain.vo.LoginVO;
import com.food.domain.vo.UserVO;
import com.food.mapper.UserMapper;
import com.food.result.Result;
import com.food.service.LoginService;
import com.food.utils.JwtUtil;
import com.food.utils.RedisCache;
import com.food.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.food.utils.JwtUtil.JWT_TTL;

@Service
@Slf4j
public class LoginServiceImpl implements LoginService {

    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    RedisCache redisCache;
    @Autowired
    private UserMapper userMapper;

    public Result<LoginVO> login(LoginDTO loginDTO) {
        // 根据loginDTO中的userType判断是管理员还是普通用户
        if ("ADMIN".equals(loginDTO.getUserType())) {
            ThreadLocalUtil.set(loginDTO.getUserType());
            return adminLogin(loginDTO);
        } else {
            ThreadLocalUtil.set(loginDTO.getUserType());
            return userLogin(loginDTO);
        }
    }

    private Result<LoginVO> adminLogin(LoginDTO loginDTO) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword());

        Authentication authenticated = authenticationManager.authenticate(authenticationToken);
        if (authenticated == null) {
            throw new RuntimeException("管理员账号或密码错误");
        }

        Admin loginAdmin = (Admin) authenticated.getPrincipal();
        String adminId = loginAdmin.getAdminId().toString();

        String jwt = JwtUtil.createJWT(adminId, Collections.singletonMap("userType", "ADMIN"), JWT_TTL);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(jwt);

        UserVO userVO = new UserVO();
        userVO.setUser(loginAdmin);
        // 设置管理员角色和类型
        userVO.setRoles(Collections.singletonList("ADMIN"));
        userVO.setUserType("ADMIN");
        userVO.setPhone(loginAdmin.getPhone());
        userVO.setUserId(loginAdmin.getAdminId());
        loginVO.setUser(userVO);

        redisCache.setCacheObject("login:"+"ADMIN:"+adminId,userVO);

        log.info("登录成功:{}", loginVO);
        return Result.success(loginVO);
    }


    private Result<LoginVO> userLogin(LoginDTO loginDTO) {
        //1.封装Authentication对象
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword());

        //2.通过AuthenticationManager的authenticate方法来进行用户认证
        Authentication authenticated = authenticationManager.authenticate(authenticationToken);
        if (authenticated == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        //3.在Authentication中获取用户信息
        User loginUser = (User) authenticated.getPrincipal();
        if (loginUser.getStatus() != 1) {
            throw new RuntimeException("该用户已被禁用");
        }
        String userId = loginUser.getUserId().toString();

        //4.认证通过生成token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userType", "USER");
        String jwt = JwtUtil.createJWT(userId, claims, JWT_TTL);

        //5.构建LoginVO对象
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(jwt);

        //将User转换为UserVO
        UserVO userVO = new UserVO();
        userVO.setUser(loginUser);
        // 设置用户角色和类型
        userVO.setRoles(Collections.singletonList("USER"));
        userVO.setUserType("USER");
        userVO.setPhone(loginUser.getPhone());
        userVO.setUserId(loginUser.getUserId());
        loginVO.setUser(userVO);

        redisCache.setCacheObject("login:"+"USER:"+userId,userVO);

        log.info("登录成功:{}", loginVO);
        return Result.success(loginVO);
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        //加密
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User();
        registerDTO.setPassword(encoder.encode(registerDTO.getPassword()));
        BeanUtils.copyProperties(registerDTO, user);
        userMapper.register(user);
    }
}
