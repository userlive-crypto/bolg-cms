package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long articleId;
    private String content;
    private Long parentId;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private LocalDateTime createdAt;
    private List<CommentVO> children;
}
