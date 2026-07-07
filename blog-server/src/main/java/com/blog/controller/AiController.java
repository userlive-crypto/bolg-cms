package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.AiArticleDTO;
import com.blog.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/summary")
    public Result<String> summary(@RequestBody @Valid AiArticleDTO dto) {
        return Result.ok(aiService.generateSummary(dto));
    }

    @PostMapping("/tags")
    public Result<List<String>> tags(@RequestBody @Valid AiArticleDTO dto) {
        return Result.ok(aiService.recommendTags(dto));
    }
}
