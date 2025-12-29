package com.food.service;

import com.food.domain.dto.UserUpdateDTO;
import com.food.domain.po.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.food.domain.vo.UserVO;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
public interface IUserService extends IService<User> {

    public User findByName(String name);

    UserVO updateUserProfile(Integer userId, UserUpdateDTO userDTO);
}
