package com.food.mapper;

import com.food.domain.dto.DishPageQueryDTO;
import com.food.domain.po.Dish;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.food.domain.vo.DishVO;
import com.github.pagehelper.Page;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
public interface DishMapper extends BaseMapper<Dish> {

    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);


    void saveDish(Dish dish);

    void updateDish(Dish dish);
}
