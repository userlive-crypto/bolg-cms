package com.blog.mapper;

import com.blog.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM t_category ORDER BY sort_order ASC, id ASC")
    List<Category> findAll();

    @Select("SELECT * FROM t_category WHERE id = #{id}")
    Category findById(Long id);

    @Select("SELECT * FROM t_category WHERE name = #{name}")
    Category findByName(String name);

    int insert(Category category);

    int update(Category category);

    @Delete("DELETE FROM t_category WHERE id = #{id}")
    int deleteById(Long id);
}
