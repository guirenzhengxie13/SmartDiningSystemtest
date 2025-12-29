package com.food.controller.user;

import com.food.domain.dto.DishPageQueryDTO;
import com.food.result.PageResult;
import com.food.result.Result;
import com.food.service.IDishService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@Slf4j
@Api(tags = "菜品展示")
public class UserDishController {

    @Autowired
    IDishService dishService;

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @GetMapping("/dishes")
    @ApiOperation("菜品分页查询")
    public Result<PageResult> page(@ModelAttribute DishPageQueryDTO dishPageQueryDTO){
        log.info("菜品分类查询{}",dishPageQueryDTO);
        PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }
}
