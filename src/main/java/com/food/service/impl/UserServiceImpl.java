package com.food.service.impl;

import com.food.domain.dto.UserUpdateDTO;
import com.food.domain.po.User;
import com.food.domain.vo.UserVO;
import com.food.mapper.UserMapper;
import com.food.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.utils.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RedisCache redisCache;

    @Override
    public User findByName(String name) {
        User user = userMapper.findByUsername(name);
        return user;
    }

    @Transactional
    @Override
    public UserVO updateUserProfile(Integer userId, UserUpdateDTO userDTO) {
        userMapper.updateUserProfile(userId,userDTO);
        String cacheKey = "login:USER:" + userId;
        redisCache.deleteObject(cacheKey);
        UserVO userVO = updateRedisCache(userId);
        return userVO;
    }

    private UserVO updateRedisCache(Integer userId) {
        // 从数据库查询最新的用户信息
        User user = userMapper.selectByUserId(userId);

        // 构建新的 UserVO 对象
        UserVO userVO = new UserVO();
        userVO.setUser(user);
        userVO.setRoles(Collections.singletonList("USER"));
        userVO.setUserType("USER");
        userVO.setPhone(user.getPhone());
        userVO.setUserId(user.getUserId());

        // 更新 Redis 缓存
        redisCache.setCacheObject("login:USER:" + userId, userVO);
        return userVO;
    }
}
