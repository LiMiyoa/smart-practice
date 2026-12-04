package com.review.dto;

import lombok.Data;

@Data
public class KnowledgeStatDTO {
    private String name;      // 知识点名称
    private Double value;     // 掌握度 (0-100)
}
