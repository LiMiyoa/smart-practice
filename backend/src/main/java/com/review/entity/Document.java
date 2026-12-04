package com.review.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@Data
@TableName("documents")
public class Document {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String filePath;
    private String fileName;
    private String subject;          // 新增：科目
    private Integer questionCount;
    private Long userId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime uploadTime;
}