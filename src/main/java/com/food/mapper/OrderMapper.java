package com.food.mapper;

import com.food.domain.dto.OrderPageQueryDTO;
import com.food.domain.dto.OrderStatusDTO;
import com.food.domain.po.Order;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
public interface OrderMapper extends BaseMapper<Order> {

    void submit(Order order);

    Page<Order> pageQuery(OrderPageQueryDTO orderPageQueryDTO);

    @Update("update `order` set status = #{statusDTO.status} where order_id = #{orderId}")
    void updateStatus(Long orderId, OrderStatusDTO statusDTO);

    @Delete("delete from `order` where order_id = #{orderId} ")
    void deleteByOrderId(Long orderId);
}
