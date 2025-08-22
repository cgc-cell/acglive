package com.acglive.api.consumer;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import com.acglive.model.entity.Category;

import java.util.List;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 分类接口客户端
 */
@FeignClient(name = "acglive-admin")
public interface CategoryClient {

    @GetMapping("/inner/getAllCategory")
    List<Category> getAllCategory();
}
