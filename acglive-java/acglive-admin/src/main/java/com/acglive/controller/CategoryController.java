package com.acglive.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.annotation.AuthCheck;
import com.acglive.common.BaseResponse;
import com.acglive.common.DeleteRequest;
import com.acglive.common.HttpStatusCode;
import com.acglive.common.ResultUtils;
import com.acglive.constant.UserConstant;
import com.acglive.exception.ThrowUtils;
import com.acglive.model.dto.category.CategoryAddRequest;
import com.acglive.model.dto.category.CategoryChangeSortRequest;
import com.acglive.model.dto.category.CategoryQueryRequest;
import com.acglive.model.dto.category.CategoryUpdateRequest;
import com.acglive.model.entity.Category;
import com.acglive.service.CategoryService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author cgc
 * @date 2024/11/26
 * @description: 分类接口
 */
@Api(tags = "分类接口")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    @ApiOperation(value = "查询分类")
    @PostMapping("/queryCategory")
    public BaseResponse<List<Category>> queryCategory(@RequestBody CategoryQueryRequest categoryQueryRequest) {
        ThrowUtils.throwIf(categoryQueryRequest == null, HttpStatusCode.PARAMS_ERROR);
        List<Category> list = categoryService.queryCategory(categoryQueryRequest);
        return ResultUtils.success(list);
    }

    @ApiOperation(value = "添加分类")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/addCategory")
    public BaseResponse<Boolean> addCategory(@RequestBody CategoryAddRequest categoryAddRequest) {
        ThrowUtils.throwIf(categoryAddRequest == null, HttpStatusCode.PARAMS_ERROR);
        Boolean res = categoryService.addCategory(categoryAddRequest);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "修改分类")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/updateCategory")
    public BaseResponse<Boolean> updateCategory(@RequestBody CategoryUpdateRequest categoryUpdateRequest) {
        ThrowUtils.throwIf(categoryUpdateRequest == null, HttpStatusCode.PARAMS_ERROR);
        Boolean res = categoryService.updateCategory(categoryUpdateRequest);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "删除分类")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/deleteCategory")
    public BaseResponse<Boolean> deleteCategory(@RequestBody DeleteRequest deleteRequest) {
        ThrowUtils.throwIf(deleteRequest == null, HttpStatusCode.PARAMS_ERROR);
        boolean res = categoryService.deleteCategory(deleteRequest);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "修改分类排序")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @PostMapping("/changeSortCategory")
    public BaseResponse<Boolean> changeSortCategory(@RequestBody CategoryChangeSortRequest categoryChangeSortRequest) {
        boolean res = categoryService.changeSortCategory(categoryChangeSortRequest);
        return ResultUtils.success(res);
    }
}
