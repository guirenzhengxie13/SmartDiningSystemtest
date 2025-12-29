package com.food.mapper;

import com.food.domain.po.OrderDish;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.food.domain.vo.OrderDishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
public interface OrderDishMapper extends BaseMapper<OrderDish> {

    @Insert("insert into order_dish(order_id, dish_id, quantity) values(#{orderId},#{dishId},#{quantity}) ")
    void submit(OrderDish orderDish);

    @Select("select d.dish_name,od.quantity,d.price from order_dish as od ,dish as d where order_id = #{orderId} and d.dish_id = od.dish_id ")
    List<OrderDishVO> selectByOrderId(Integer orderId);

    @Delete("delete from order_dish where order_id = #{orderId} ")
    void deleteByOrderId(Long orderId);
}
