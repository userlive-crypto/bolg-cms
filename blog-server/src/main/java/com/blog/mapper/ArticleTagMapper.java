package com.blog.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArticleTagMapper {

    @Insert("INSERT INTO t_article_tag(article_id, tag_id) VALUES(#{articleId}, #{tagId})")
    int insert(@Param("articleId") Long articleId, @Param("tagId") Long tagId);

    @Delete("DELETE FROM t_article_tag WHERE article_id = #{articleId}")
    int deleteByArticleId(Long articleId);

    @Delete("DELETE FROM t_article_tag WHERE tag_id = #{tagId}")
    int deleteByTagId(Long tagId);

    @Select("SELECT tag_id FROM t_article_tag WHERE article_id = #{articleId}")
    List<Long> findTagIdsByArticleId(Long articleId);
}
