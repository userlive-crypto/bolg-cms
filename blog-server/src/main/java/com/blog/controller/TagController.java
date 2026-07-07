package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.TagDTO;
import com.blog.entity.Tag;
import com.blog.security.PermissionUtil;
import com.blog.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public Result<List<Tag>> list() {
        return Result.ok(tagService.list());
    }

    @PostMapping
    public Result<Tag> create(@RequestBody @Valid TagDTO dto) {
        PermissionUtil.requireAdmin();
        return Result.ok(tagService.create(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        PermissionUtil.requireAdmin();
        tagService.delete(id);
        return Result.ok();
    }
}
