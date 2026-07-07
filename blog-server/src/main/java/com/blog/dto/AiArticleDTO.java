package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class AiArticleDTO {

    @Size(max = 200, message = "标题不能超过200个字符")
    private String title;

    @NotBlank(message = "正文不能为空")
    @Size(max = 12000, message = "正文不能超过12000个字符")
    private String content;

    private List<String> existingTags;
}
