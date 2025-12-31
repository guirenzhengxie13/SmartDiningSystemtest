package com.food.controller.admin;


import com.food.domain.dto.DishDTO;
import com.food.domain.dto.DishPageQueryDTO;
import com.food.result.PageResult;
import com.food.result.Result;
import com.food.service.IDishService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author clseven
 * @since 2025-06-01
 */
@RestController
@RequestMapping("/api/admin/dishes")
@Slf4j
@Api(tags = "菜品管理")
public class DishController {

    @Autowired
    IDishService dishService;

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @GetMapping()
    @ApiOperation("菜品分页查询")
    public Result<PageResult> page(@ModelAttribute DishPageQueryDTO dishPageQueryDTO){
        log.info("菜品分类查询{}",dishPageQueryDTO);
        PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @PostMapping()
    @ApiOperation("新增菜品")
    public Result save(@RequestBody DishDTO dishDTO){
        log.info("新增菜品：{}",dishDTO);
        dishService.saveDish(dishDTO);
        return Result.success();
    }

    /**
     * 修改菜品数据
     * @param dishDTO
     * @return
     */
    @PutMapping("/{dishId}")
    @ApiOperation("修改菜品")
    public Result update(@RequestBody DishDTO dishDTO){
        log.info("修改菜品{}",dishDTO);
        dishService.updateDish(dishDTO);
        return Result.success();
    }

    /**
     * 删除菜品数据
     * @param dishId
     * @return
     */
    @DeleteMapping("/{dishId}")
    @ApiOperation("删除菜品")
    public Result delete(@PathVariable Long dishId){
        log.info("删除菜品{}",dishId);
        dishService.deleteById(dishId);
        return Result.success();
    }

    // 配置图片存储路径
    // 在Docker容器中，此路径将映射到/app/images（通过docker-compose.yml的volumes配置）
    // 本地开发时会自动创建images目录
    private static final String UPLOAD_PATH = "/app/images/";
    
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        log.info("上传图片");
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        try {
            // 创建目录（如果不存在）
            File dir = new File(UPLOAD_PATH);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID() + suffix;

            // 保存文件
            File dest = new File(UPLOAD_PATH + fileName);
            file.transferTo(dest);

            String imageUrl = "/images/" + fileName;
            return Result.success(imageUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败");
        }
    }
}
