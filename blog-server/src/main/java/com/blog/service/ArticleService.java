package com.blog.service;

import com.blog.common.PageResult;
import com.blog.dto.ArticleCreateDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.vo.ArticleListVO;
import com.blog.vo.ArticleVO;

public interface ArticleService {

    PageResult<ArticleListVO> page(ArticleQueryDTO query);

    PageResult<ArticleListVO> pageMine(ArticleQueryDTO query);

    ArticleListVO randomPublished();

    ArticleVO getDetail(Long id);

    void create(ArticleCreateDTO dto);

    void update(Long id, ArticleCreateDTO dto);

    void delete(Long id);
}
