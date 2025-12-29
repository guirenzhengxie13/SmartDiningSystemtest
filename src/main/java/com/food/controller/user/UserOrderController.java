package com.food.controller.user;


import com.food.domain.dto.DishPageQueryDTO;
import com.food.domain.dto.OrderDTO;
import com.food.domain.dto.OrderDishDTO;
import com.food.domain.dto.OrderPageQueryDTO;
import com.food.domain.vo.OrderIdVO;
import com.food.domain.vo.OrderVO;
import com.food.domain.vo.UserVO;
import com.food.result.PageResult;
import com.food.result.Result;
import com.food.service.IOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
@RestController
@RequestMapping("/api/user")
@Slf4j
@Api(tags = "订单")
public class UserOrderController {

    @Autowired
    IOrderService orderService;

    @PostMapping("/orders")
    @ApiOperation("提交订单")
    public Result<OrderIdVO> SubmitOrder(@RequestBody OrderDTO orderDTO) {
        log.info("提交的订单{}", orderDTO);
        OrderIdVO orderIdVO = orderService.submit(orderDTO);
        log.info("返回的数据{}", orderIdVO);
        return Result.success(orderIdVO);
    }


    @GetMapping("/orders/detail")
    @ApiOperation("订单分页查询")
    public Result<PageResult> page(OrderPageQueryDTO orderPageQueryDTO ) {
        log.info("订单分页查询{}",orderPageQueryDTO);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserVO userVO = (UserVO) authentication.getPrincipal();
        Integer userId = userVO.getUserId();
        PageResult pageResult = orderService.pageQueryByUserId(orderPageQueryDTO,userId);
        log.info("返回{}",pageResult);
        return Result.success(pageResult);
    }
}
