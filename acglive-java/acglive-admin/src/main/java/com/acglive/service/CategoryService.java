package com.acglive.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.acglive.common.DeleteRequest;
import com.acglive.model.dto.category.CategoryAddRequest;
import com.acglive.model.dto.category.CategoryChangeSortRequest;
import com.acglive.model.dto.category.CategoryQueryRequest;
import com.acglive.model.dto.category.CategoryUpdateRequest;
import com.acglive.model.entity.Category;

import java.util.List;

/**
 * @author fangyuan
 * @description 针对表【category(分类表)】的数据库操作Service
 * @createDate 2024-11-27 00:11:01
 */
public interface CategoryService extends IService<Category> {

    List<Category> getAllCategory();

    List<Category> queryCategory(CategoryQueryRequest categoryQueryRequest);

    Boolean addCategory(CategoryAddRequest categoryAddRequest);

    Boolean updateCategory(CategoryUpdateRequest categoryUpdateRequest);

    Boolean deleteCategory(DeleteRequest deleteRequest);

    Boolean changeSortCategory(CategoryChangeSortRequest categoryChangeSortRequest);

    QueryWrapper<Category> getQueryWrapper(CategoryQueryRequest categoryQueryRequest);
}
