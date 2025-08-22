package com.acglive.api.provider;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.acglive.model.entity.Category;
import com.acglive.service.CategoryService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 分类接口提供者
 */
@RestController
@RequestMapping("/inner")
public class CategoryApi {

    @Resource
    private CategoryService categoryService;

    @GetMapping("/getAllCategory")
    public List<Category> getAllCategory() {
        List<Category> allCategory = categoryService.getAllCategory();
        System.out.println(allCategory);
        return allCategory;
    }
}
