package com.blog.mapper;

import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.vo.ArticleListVO;
import com.blog.vo.ArticleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArticleMapper {

    List<ArticleListVO> selectPage(@Param("query") ArticleQueryDTO query,
                                   @Param("offset") int offset,
                                   @Param("pageSize") int pageSize);

    long countPage(@Param("query") ArticleQueryDTO query);

    ArticleListVO selectRandomPublished();

    ArticleVO selectDetail(Long id);

    @Select("SELECT * FROM t_article WHERE id = #{id}")
    Article findById(Long id);

    int insert(Article article);

    int update(Article article);

    @Update("DELETE FROM t_article WHERE id = #{id}")
    int deleteById(Long id);

    @Update("UPDATE t_article SET view_count = view_count + 1 WHERE id = #{id}")
    int increaseViewCount(Long id);
}
