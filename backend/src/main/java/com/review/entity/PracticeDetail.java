package com.review.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("practice_details")
public class PracticeDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private Long questionId;
    private String userAnswer;
    private Boolean isCorrect;
    private BigDecimal aiScore;
    private String aiComment;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
