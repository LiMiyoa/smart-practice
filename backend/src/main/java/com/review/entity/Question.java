package com.review.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("questions")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long docId;
    private String section;
    private String type;
    private String content;
    private String options;
    private String answer;
    private String analysis;
    private String knowledgePoint;
    private Integer difficulty;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}