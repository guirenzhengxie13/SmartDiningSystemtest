package com.food.mapper;

import com.food.domain.dto.LoginDTO;
import com.food.domain.dto.UserUpdateDTO;
import com.food.domain.po.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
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
public interface UserMapper extends BaseMapper<User> {

    @Select("select * from user where username = #{name}")
    User findByUsername(String name);

    @Insert("insert into user(username, password, phone,membership_level,status) values (#{username},#{password},#{phone},'Lv0',1)")
    void register(User user);

    @Update("update user set username = #{userDTO.username} ,phone = #{userDTO.phone} where user_id = #{userId}")
    void updateUserProfile(Integer userId, UserUpdateDTO userDTO);

    @Select("select * from user where user_id = #{userId} ")
    User selectByUserId(Integer userId);
}
