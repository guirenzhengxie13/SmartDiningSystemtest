package com.food.service;

import com.food.domain.dto.OrderDTO;
import com.food.domain.dto.OrderPageQueryDTO;
import com.food.domain.dto.OrderStatusDTO;
import com.food.domain.po.Order;
import com.baomidou.mybatisplus.extension.service.IService;
import com.food.domain.vo.OrderIdVO;
import com.food.result.PageResult;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
public interface IOrderService extends IService<Order> {

    OrderIdVO submit(OrderDTO orderDTO);

    PageResult pageQuery(OrderPageQueryDTO orderPageQueryDTO);

    void updateStatus(Long orderId, OrderStatusDTO statusDTO);

    void deleteById(Long orderId);

    PageResult pageQueryByUserId(OrderPageQueryDTO orderPageQueryDTO, Integer userId);
}
