package com.review.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.review.service.DeepSeekService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class DeepSeekServiceImpl implements DeepSeekService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String DEEPSEEK_URL = "https://api.deepseek.com/v1/chat/completions";

    @Override
    public Map<String, Object> gradeSubjective(String question, String standardAnswer, String studentAnswer) {
        String prompt = String.format(
                "你是一位严谨的课程助教，请批改以下主观题。\n题目：%s\n参考答案：%s\n学生答案：%s\n请给出得分（百分制）并附详细评语，指出优点和不足。输出格式为JSON: {\"score\": 数字, \"comment\": \"评语文本\"}",
                question, standardAnswer, studentAnswer
        );
        return callDeepSeek(prompt);
    }

    @Override
    public Map<String, Object> generateAnalysis(String question, String answer) {
        String prompt = String.format(
                "请为以下题目生成详细的解析：\n题目：%s\n答案：%s\n请给出详细的解题思路和知识点讲解。",
                question, answer
        );
        return callDeepSeek(prompt);
    }

    private Map<String, Object> callDeepSeek(String prompt) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", new Object[]{
                    Map.of("role", "user", "content", prompt)
            });
            requestBody.put("temperature", 0.5);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);

            ResponseEntity<String> response = restTemplate.postForEntity(DEEPSEEK_URL, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();
                log.info("DeepSeek 返回原始结果：{}", responseBody);
                JsonNode root = objectMapper.readTree(responseBody);
                String content = root.path("choices").path(0).path("message").path("content").asText();
                return objectMapper.readValue(content, Map.class);
            } else {
                log.error("DeepSeek 调用失败，状态码：{}", response.getStatusCode());
                return fallbackResult("API 请求失败");
            }
        } catch (Exception e) {
            log.error("DeepSeek 调用异常", e);
            return fallbackResult("异常：" + e.getMessage());
        }
    }

    private Map<String, Object> fallbackResult(String errorMsg) {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("score", 0);
        fallback.put("comment", "AI 批改失败：" + errorMsg);
        return fallback;
    }
}