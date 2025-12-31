package com.food.service.impl;

import com.food.domain.po.Admin;
import com.food.domain.po.User;
import com.food.domain.security.AdminUserDetails;
import com.food.domain.security.UserDetailsImpl;
import com.food.service.IAdminService;
import com.food.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Collections;
import java.util.Map;

import org.springframework.stereotype.Service;
import com.food.utils.ThreadLocalUtil;

// 新增UserDetailsService实现类
@Service
@Slf4j
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private IUserService userService;
    @Autowired
    private IAdminService adminService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String userType = ThreadLocalUtil.get();
        log.info("当前线程用户类型: {}", userType);

        if ("ADMIN".equalsIgnoreCase(userType)) {
            Admin admin = adminService.findByName(username);
            if (admin == null) throw new UsernameNotFoundException("管理员不存在");
            return new AdminUserDetails(admin);
        }

        User user = userService.findByName(username);
        if (user == null) throw new UsernameNotFoundException("用户不存在");
        return new UserDetailsImpl(user);
    }
}



