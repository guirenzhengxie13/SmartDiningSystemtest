package com.food.service.impl;

import com.food.domain.dto.UserUpdateDTO;
import com.food.domain.po.Admin;
import com.food.domain.vo.UserVO;
import com.food.mapper.AdministratorMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.service.IAdminService;
import com.food.utils.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
public class AdminServiceImpl extends ServiceImpl<AdministratorMapper, Admin> implements IAdminService {

    @Autowired
    private AdministratorMapper administratorMapper;
    @Autowired
    private RedisCache redisCache;

    @Override
    public Admin findByName(String name) {
        Admin admin = administratorMapper.findByAdminName(name);
        return admin;
    }

    @Override
    public UserVO updateAdminProfile(Integer userId, UserUpdateDTO userDTO) {
        administratorMapper.updateAdminProfile(userId,userDTO);
        String cacheKey = "login:ADMIN:" + userId;
        redisCache.deleteObject(cacheKey);
        UserVO userVO = updateRedisCache(userId);
        return userVO;
    }

    private UserVO updateRedisCache(Integer adminId) {
        // 从数据库查询最新的用户信息
        Admin admin = administratorMapper.selectById(adminId);

        // 构建新的 UserVO 对象
        UserVO userVO = new UserVO();
        userVO.setUser(admin);
        userVO.setRoles(Collections.singletonList("ADMIN"));
        userVO.setUserType("ADMIN");
        userVO.setPhone(admin.getPhone());
        userVO.setUserId(admin.getAdminId());

        // 更新 Redis 缓存
        redisCache.setCacheObject("login:ADMIN:" + adminId, userVO);
        return userVO;
    }

}
