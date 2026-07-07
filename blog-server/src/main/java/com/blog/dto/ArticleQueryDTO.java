package com.blog.dto;

import lombok.Data;

@Data
public class ArticleQueryDTO {

    private Integer page = 1;
    private Integer pageSize = 10;
    private String keyword;
    private Long categoryId;
    private Long tagId;
    private Long authorId;
    private String status;

    public int offset() {
        int p = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        return (p - 1) * size;
    }
}
