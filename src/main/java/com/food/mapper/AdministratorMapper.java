package com.food.mapper;

import com.food.domain.dto.UserUpdateDTO;
import com.food.domain.po.Admin;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
public interface AdministratorMapper extends BaseMapper<Admin> {

    @Select("select * from administrator where admin_name = #{name} ")
    Admin findByAdminName(String name);

    @Update("update administrator set admin_name = #{userDTO.username},phone = #{userDTO.phone} where admin_id = #{userId}")
    void updateAdminProfile(Integer userId, UserUpdateDTO userDTO);
}
