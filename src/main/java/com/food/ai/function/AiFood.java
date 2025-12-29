package com.food.ai.function;

import com.food.domain.dto.AiDishDTO;
import com.food.domain.dto.DishDTO;
import com.food.domain.vo.DishVO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AiFood {

    @Autowired
    private DishCall dishCall;

    @Tool(description = "根据评分和价格查询推荐的美食")
    public List<DishVO> selectDish(@ToolParam(description = "查询的条件", required = true) AiDishDTO dto) {
        return dishCall.recommendList(dto);
    }
}
