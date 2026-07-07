package com.blog.mapper;

import com.blog.entity.Tag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper {

    @Select("SELECT * FROM t_tag ORDER BY id ASC")
    List<Tag> findAll();

    @Select("SELECT * FROM t_tag WHERE id = #{id}")
    Tag findById(Long id);

    @Select("SELECT * FROM t_tag WHERE name = #{name}")
    Tag findByName(String name);

    @Select("SELECT t.* FROM t_tag t JOIN t_article_tag at ON t.id = at.tag_id WHERE at.article_id = #{articleId}")
    List<Tag> findByArticleId(Long articleId);

    int insert(Tag tag);

    @Delete("DELETE FROM t_tag WHERE id = #{id}")
    int deleteById(Long id);
}
