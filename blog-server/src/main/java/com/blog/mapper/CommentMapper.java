package com.blog.mapper;

import com.blog.entity.Comment;
import com.blog.vo.CommentVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper {

    List<CommentVO> findByArticleId(Long articleId);

    int insert(Comment comment);

    @Select("SELECT * FROM t_comment WHERE id = #{id}")
    Comment findById(Long id);

    @Delete("DELETE FROM t_comment WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM t_comment WHERE article_id = #{articleId}")
    int deleteByArticleId(Long articleId);
}
