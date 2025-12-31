package com.food.service.impl;

import com.food.domain.dto.OrderDTO;
import com.food.domain.dto.OrderDishDTO;
import com.food.domain.dto.OrderPageQueryDTO;
import com.food.domain.dto.OrderStatusDTO;
import com.food.domain.po.Dish;
import com.food.domain.po.Order;
import com.food.domain.po.OrderDish;
import com.food.domain.vo.OrderDishVO;
import com.food.domain.vo.OrderIdVO;
import com.food.domain.vo.OrderVO;
import com.food.mapper.DishMapper;
import com.food.mapper.OrderDishMapper;
import com.food.mapper.OrderMapper;
import com.food.result.PageResult;
import com.food.service.IOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.xiaoymin.knife4j.core.util.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDishMapper orderDishMapper;
    @Autowired
    private DishMapper dishMapper;

    @Override
    @Transactional
    public OrderIdVO submit(OrderDTO orderDTO) {
        Order order = new Order();
        BeanUtils.copyProperties(orderDTO, order);
        //设置状态和时间
        order.setStatus("已下单");
        order.setCreateTime(LocalDateTime.now());

        orderMapper.submit(order);

        //设置菜品购买情况
        OrderDish orderDish = new OrderDish();
        for (OrderDishDTO orderDishDTO : orderDTO.getOrderDishes()) {
            orderDish.setDishId(orderDishDTO.getDishId());
            orderDish.setQuantity(orderDishDTO.getQuantity());
            orderDish.setOrderId(order.getOrderId());
            //插入
            orderDishMapper.submit(orderDish);

            Dish dish = dishMapper.selectById(orderDishDTO.getDishId());
            dish.setMonthlySales(dish.getMonthlySales() + orderDishDTO.getQuantity());
            dishMapper.updateDish(dish);
        }

        OrderIdVO orderIdVO = new OrderIdVO();
        orderIdVO.setOrderId(order.getOrderId());

        return orderIdVO;
    }

    /**
     * 订单分页查询
     * @param orderPageQueryDTO
     * @return
     */
    @Transactional
    @Override
    public PageResult pageQuery(OrderPageQueryDTO orderPageQueryDTO) {
        PageHelper.startPage(orderPageQueryDTO.getPage(), orderPageQueryDTO.getPageSize());
        Page<Order> page = orderMapper.pageQuery(orderPageQueryDTO);
        List<OrderVO> orderVOList = new ArrayList<>();
        List<Order> ordersList = page.getResult();
        if (!CollectionUtils.isEmpty(ordersList)) {
            for (Order order : ordersList) {
                OrderVO orderVO = new OrderVO();
                BeanUtils.copyProperties(order, orderVO);
                //获取订单菜品详情
                List<OrderDishVO> orderDishVOList = orderDishMapper.selectByOrderId(order.getOrderId());
                orderVO.setOrderDishVOList(orderDishVOList);
                orderVOList.add(orderVO);
            }
        }
        return new PageResult(page.getTotal(), orderVOList);
    }

    @Override
    public void updateStatus(Long orderId, OrderStatusDTO statusDTO) {
        orderMapper.updateStatus(orderId,statusDTO);
    }

    @Transactional
    @Override
    public void deleteById(Long orderId) {
        //删除订单数据
        orderMapper.deleteByOrderId(orderId);
        //删除订单菜品详情
        orderDishMapper.deleteByOrderId(orderId);
    }

    @Transactional
    @Override
    public PageResult pageQueryByUserId(OrderPageQueryDTO orderPageQueryDTO, Integer userId) {
        PageHelper.startPage(orderPageQueryDTO.getPage(), orderPageQueryDTO.getPageSize());
        orderPageQueryDTO.setUserId(userId);
        Page<Order> page = orderMapper.pageQuery(orderPageQueryDTO);
        List<OrderVO> orderVOList = new ArrayList<>();
        List<Order> ordersList = page.getResult();
        if (!CollectionUtils.isEmpty(ordersList)) {
            for (Order order : ordersList) {
                OrderVO orderVO = new OrderVO();
                BeanUtils.copyProperties(order, orderVO);
                //获取订单菜品详情
                List<OrderDishVO> orderDishVOList = orderDishMapper.selectByOrderId(order.getOrderId());
                orderVO.setOrderDishVOList(orderDishVOList);
                orderVOList.add(orderVO);
            }
        }
        return new PageResult(page.getTotal(), orderVOList);
    }
}