package com.food.service;

import com.food.domain.dto.UserUpdateDTO;
import com.food.domain.po.Admin;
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
public interface IAdminService extends IService<Admin> {

    public Admin findByName(String name);

    UserVO updateAdminProfile(Integer userId, UserUpdateDTO userDTO);
}
