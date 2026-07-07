package com.blog.service;

import com.blog.dto.AiArticleDTO;

import java.util.List;

public interface AiService {

    String generateSummary(AiArticleDTO dto);

    List<String> recommendTags(AiArticleDTO dto);
}
