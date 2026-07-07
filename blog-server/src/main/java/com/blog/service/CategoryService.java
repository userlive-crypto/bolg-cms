package com.blog.service;

import com.blog.dto.CategoryDTO;
import com.blog.entity.Category;

import java.util.List;

public interface CategoryService {

    List<Category> list();

    void create(CategoryDTO dto);

    void update(Long id, CategoryDTO dto);

    void delete(Long id);
}
