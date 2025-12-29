package com.food.domain.dto;

import lombok.Data;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;

@Data
public class AiDishDTO {
    @ToolParam(required = false, description = "菜品评分，比如评分高对应4.5，中等对应4.0，低对应3.0，最低是0.0")
    private Double rating;




    @ToolParam(required = false, description = "菜品价格，单位元，比如便宜对应15.0、中等对应30.0、贵对应50.0")
    private Double price;

//    @ToolParam(required = false, description = "月销量")
//    private Double monthly_sales;

    @ToolParam(required = false, description = "月销量排序规则：asc（升序/最少）、desc（降序/最多），默认desc")
    private String monthlySalesSort;

}
