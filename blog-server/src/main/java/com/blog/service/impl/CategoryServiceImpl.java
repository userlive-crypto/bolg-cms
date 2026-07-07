package com.blog.service.impl;

import com.blog.common.BusinessException;
import com.blog.dto.CategoryDTO;
import com.blog.entity.Category;
import com.blog.mapper.CategoryMapper;
import com.blog.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<Category> list() {
        return categoryMapper.findAll();
    }

    @Override
    public void create(CategoryDTO dto) {
        if (categoryMapper.findByName(dto.getName()) != null) {
            throw new BusinessException("分类名称已存在");
        }
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        categoryMapper.insert(category);
    }

    @Override
    public void update(Long id, CategoryDTO dto) {
        Category exist = categoryMapper.findById(id);
        if (exist == null) {
            throw new BusinessException("分类不存在");
        }
        Category other = categoryMapper.findByName(dto.getName());
        if (other != null && !other.getId().equals(id)) {
            throw new BusinessException("分类名称已存在");
        }
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        category.setId(id);
        categoryMapper.update(category);
    }

    @Override
    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }
}
