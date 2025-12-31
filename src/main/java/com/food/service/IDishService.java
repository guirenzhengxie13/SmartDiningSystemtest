package com.food.service;

import com.food.domain.dto.DishDTO;
import com.food.domain.dto.DishPageQueryDTO;
import com.food.domain.po.Dish;
import com.baomidou.mybatisplus.extension.service.IService;
import com.food.result.PageResult;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
public interface IDishService extends IService<Dish> {

    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    void saveDish(DishDTO dishDTO);

    void updateDish(DishDTO dishDTO);

    void deleteById(Long dishId);
}
