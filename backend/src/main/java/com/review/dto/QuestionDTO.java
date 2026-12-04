package com.review.dto;

import lombok.Data;
import java.util.Map;

@Data
public class QuestionDTO {
    private Long id;
    private String type;
    private String content;
    private Map<String, String> options;
    private String answer;
    private String analysis;
    private String knowledgePoint;
    private Integer difficulty;
}