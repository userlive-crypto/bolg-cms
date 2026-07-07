package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.CommentCreateDTO;
import com.blog.security.PermissionUtil;
import com.blog.service.CommentService;
import com.blog.vo.CommentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public Result<List<CommentVO>> list(@RequestParam Long articleId) {
        return Result.ok(commentService.listByArticle(articleId));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid CommentCreateDTO dto) {
        commentService.create(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        PermissionUtil.requireAdmin();
        commentService.delete(id);
        return Result.ok();
    }
}
