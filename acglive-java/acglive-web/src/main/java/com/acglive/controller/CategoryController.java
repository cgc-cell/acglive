package com.acglive.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.api.consumer.CategoryClient;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.model.entity.Category;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author cgc
 * @date 2024/11/27
 * @description:
 */
@Api(tags = "分类接口")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    private CategoryClient categoryClient;

    @ApiOperation(value = "获取所有分类")
    @GetMapping("/getAllCategory")
    public BaseResponse<List<Category>> getAllCategory() {
        List<Category> list = categoryClient.getAllCategory();
        return ResultUtils.success(list);
    }
}
