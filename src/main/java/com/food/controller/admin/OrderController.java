package com.food.controller.admin;


import com.food.domain.dto.OrderPageQueryDTO;
import com.food.domain.dto.OrderStatusDTO;
import com.food.domain.po.Order;
import com.food.result.PageResult;
import com.food.result.Result;
import com.food.service.IOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/api/admin")
@Slf4j
@Api(tags = "订单管理")
public class OrderController {

    @Autowired
    private IOrderService orderService;

    @GetMapping("/orders")
    @ApiOperation("订单分页查询")
    public Result<PageResult> page(OrderPageQueryDTO orderPageQueryDTO ) {
        log.info("订单分页查询{}",orderPageQueryDTO);
        PageResult pageResult = orderService.pageQuery(orderPageQueryDTO);
        log.info("返回{}",pageResult);
        return Result.success(pageResult);
    }

    @PutMapping("/orders/{orderId}/status")
    @ApiOperation("修改订单状态")
    public Result update(@PathVariable Long orderId, @RequestBody OrderStatusDTO statusDTO) {
        log.info("订单{},修改状态为{}",orderId,statusDTO);
        orderService.updateStatus(orderId,statusDTO);
        return Result.success();
    }

    @DeleteMapping("/orders/{orderId}")
    @ApiOperation("删除订单")
    public Result delete(@PathVariable Long orderId) {
        log.info("删除订单{}",orderId);
        orderService.deleteById(orderId);
        return Result.success();
    }
}
