package com.blog.service;

import com.blog.dto.CommentCreateDTO;
import com.blog.vo.CommentVO;

import java.util.List;

public interface CommentService {

    List<CommentVO> listByArticle(Long articleId);

    void create(CommentCreateDTO dto);

    void delete(Long id);
}
