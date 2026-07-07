package com.blog.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Article {
    private Long id;
    private String title;
    private String content;
    private String contentHtml;
    private String summary;
    private String cover;
    private Long categoryId;
    private Long authorId;
    private String status;
    private Integer viewCount;
    private Integer isTop;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
