package com.food.ai.function;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.food.domain.dto.AiDishDTO;
import com.food.domain.po.Dish;
import com.food.domain.vo.DishVO;
import com.food.mapper.DishMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DishCall {

    @Autowired
    private DishMapper dishMapper;

    public List<DishVO> recommendList(AiDishDTO dto) {

        double defaultMinRating = 4.0; // 默认高分
        double defaultMaxPrice = 25; // 默认中等价格
        String defaultSort = "desc"; // 默认按销量降序（最多

        double finalRating = dto.getRating() != null ? dto.getRating() : defaultMinRating;
        double finalPrice = dto.getPrice() != null ? dto.getPrice() : defaultMaxPrice;
        String finalSort = dto.getMonthlySalesSort() != null ? dto.getMonthlySalesSort() : defaultSort;

        // 1. 构建查询条件（参考ProgramCall的LambdaEsQueryWrapper写法）
        LambdaQueryWrapper<Dish> wrapper = Wrappers.lambdaQuery(Dish.class)
                .ge(Dish::getRating, finalRating)
                .le(Dish::getPrice, finalPrice);

        if ("desc".equalsIgnoreCase(finalSort)) {
            wrapper.orderByDesc(Dish::getMonthlySales); // 月销量降序（最多）
        } else if ("asc".equalsIgnoreCase(finalSort)) {
            wrapper.orderByAsc(Dish::getMonthlySales); // 月销量升序（最少）
        }


        List<Dish> dishList = dishMapper.selectList(wrapper);

        // 3. 转换为DishVO（用BeanUtils等工具）
        return dishList.stream()
                .map(dish -> {
                    DishVO vo = new DishVO();
                    BeanUtils.copyProperties(dish, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
