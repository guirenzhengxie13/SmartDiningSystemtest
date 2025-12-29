package com.food.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.utils.JwtUtil;
import com.food.utils.RedisCache;
import com.food.domain.vo.UserVO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    @Autowired
    private RedisCache redisCache;
    @Autowired
    ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        log.info("进入JWT过滤器 请求URI: {} Authorization头: {}", request.getRequestURI(), request.getHeader("Authorization"));
        // 1. 获取token
        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token)) {
            // 放行
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 解析token
        String userid;
        Claims claims;
        try {
            claims = JwtUtil.parseJWT(token);
            userid = claims.getSubject();
        } catch (ExpiredJwtException e) {
            log.error("Token已过期: {}", e.getMessage());
            throw new RuntimeException("token已过期");
        } catch (MalformedJwtException e) {
            log.error("Token格式错误: {}", e.getMessage());
            throw new RuntimeException("token格式错误");
        } catch (Exception e) {
            log.error("Token验证失败: {}", e.getMessage());
            throw new RuntimeException("token非法");
        }
        
        // 3. 从redis中获取用户信息
        String userType = (String) claims.get("userType");
        log.info("用户类型: {}", userType);
        
        String redisKey = "login:" + userType + ":" + userid;
        log.info("构建Redis键: {}", redisKey);
        
        UserVO userVO = objectMapper.convertValue(redisCache.getCacheObject(redisKey), UserVO.class);
        // 添加日志打印UserVO内容
        log.info("获取到的UserVO: user={}, userType={}, roles={}, status={}",
            userVO.getUser(), userVO.getUserType(), userVO.getRoles(), userVO.getStatus());
        log.info("从Redis获取用户信息，用户存在: {}", userVO != null);
        
        if (userVO == null) {
            throw new RuntimeException("用户未登录");
        }

        // 4. 封装Authentication
        List<SimpleGrantedAuthority> authorities = userVO.getRoles().stream()
                .map(role -> role.startsWith("ROLE_") ? new SimpleGrantedAuthority(role) : new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
        log.info("用户权限列表: {}", authorities);

        // 5. 存入SecurityContextHolder
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                userVO, null, authorities);
        authenticationToken.setDetails(userType);
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        // 6. 放行
        filterChain.doFilter(request, response);
    }
}