package com.blog.service.impl;

import com.blog.common.BusinessException;
import com.blog.config.AiProperties;
import com.blog.dto.AiArticleDTO;
import com.blog.service.AiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;

    @Override
    public String generateSummary(AiArticleDTO dto) {
        String prompt = """
                Generate a Chinese summary for this blog article.
                Requirements:
                1. Use 60 to 120 Chinese characters.
                2. Return only the summary text.
                3. Do not use bullet points or explanations.

                Title: %s

                Content:
                %s
                """.formatted(text(dto.getTitle()), dto.getContent());
        return callAi("You are a blog CMS editorial assistant. Always answer in Chinese.", prompt);
    }

    @Override
    public List<String> recommendTags(AiArticleDTO dto) {
        String prompt = """
                Recommend 1 to 5 tags for this blog article.
                Requirements:
                1. You can only choose tags from the existing tag list.
                2. Return tag names only, separated by English commas.
                3. If no tag is suitable, return an empty string.
                4. Do not explain.

                Existing tags: %s

                Title: %s

                Content:
                %s
                """.formatted(String.join(", ", safeTags(dto.getExistingTags())), text(dto.getTitle()), dto.getContent());
        String content = callAi("You are a blog CMS classification assistant. Only return existing tag names.", prompt);
        return parseTags(content, dto.getExistingTags());
    }

    private String callAi(String systemPrompt, String userPrompt) {
        ensureConfigured();
        try {
            RestClient restClient = RestClient.builder()
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + aiProperties.getApiKey())
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .requestFactory(requestFactory())
                    .build();

            Map<String, Object> body = Map.of(
                    "model", aiProperties.getModel(),
                    "temperature", 0.3,
                    "stream", false,
                    "thinking", Map.of("type", "disabled"),
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    )
            );

            String raw = restClient.post()
                    .uri(aiProperties.getApiUrl())
                    .body(body)
                    .retrieve()
                    .body(String.class);
            String content = extractContent(raw);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException(50010, "AI 没有返回正文内容，请稍后重试或更换模型");
            }
            return content.trim();
        } catch (BusinessException e) {
            throw e;
        } catch (RestClientResponseException e) {
            throw new BusinessException(50010, buildAiErrorMessage(e));
        } catch (Exception e) {
            throw new BusinessException(50010, "AI 调用失败：" + e.getMessage());
        }
    }

    private String extractContent(String raw) throws Exception {
        JsonNode root = objectMapper.readTree(raw);
        JsonNode message = root.path("choices").path(0).path("message");
        String content = message.path("content").asText();
        if (StringUtils.hasText(content)) {
            return content;
        }
        String reasoningContent = message.path("reasoning_content").asText();
        if (StringUtils.hasText(reasoningContent)) {
            return reasoningContent;
        }
        String outputText = root.path("output_text").asText();
        return StringUtils.hasText(outputText) ? outputText : "";
    }

    private String buildAiErrorMessage(RestClientResponseException e) {
        int status = e.getStatusCode().value();
        if (status == 401 || status == 403) {
            return "AI 调用失败：API Key 无效或没有权限";
        }
        if (status == 429) {
            return "AI 调用失败：请求被限流或拦截，请稍后重试";
        }
        if (status >= 500) {
            return "AI 调用失败：AI 服务暂时不可用，请稍后重试";
        }
        return "AI 调用失败：HTTP " + status + "，请检查 AI 配置";
    }

    private SimpleClientHttpRequestFactory requestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeout = Math.toIntExact(Duration.ofSeconds(aiProperties.getTimeoutSeconds()).toMillis());
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return factory;
    }

    private void ensureConfigured() {
        if (!aiProperties.isEnabled()) {
            throw new BusinessException(50010, "AI 功能未开启，请先配置 ai.enabled=true");
        }
        if (!StringUtils.hasText(aiProperties.getApiUrl())
                || !StringUtils.hasText(aiProperties.getApiKey())
                || !StringUtils.hasText(aiProperties.getModel())) {
            throw new BusinessException(50010, "AI 配置不完整，请检查 api-url、api-key 和 model");
        }
    }

    private List<String> parseTags(String content, List<String> existingTags) {
        LinkedHashSet<String> existing = new LinkedHashSet<>(safeTags(existingTags));
        LinkedHashSet<String> result = new LinkedHashSet<>();
        String normalized = content
                .replace("，", ",")
                .replace("、", ",")
                .replace("\n", ",");
        for (String item : normalized.split(",")) {
            String name = item.trim();
            if (existing.contains(name)) {
                result.add(name);
            }
            if (result.size() >= 5) {
                break;
            }
        }
        return new ArrayList<>(result);
    }

    private List<String> safeTags(List<String> tags) {
        if (tags == null) {
            return List.of();
        }
        return tags.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
    }

    private String text(String value) {
        return StringUtils.hasText(value) ? value : "未命名文章";
    }
}
