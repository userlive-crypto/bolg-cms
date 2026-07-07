package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ArticleCreateDTO {

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;
    private String contentHtml;
    private String summary;
    private String cover;
    private Long categoryId;
    /** DRAFT / PUBLISHED / RECYCLED */
    private String status;
    private Integer isTop;
    private List<Long> tagIds;
}
