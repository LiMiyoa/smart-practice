package com.review.dto;

import lombok.Data;

@Data
public class DailyStatDTO {
    private String date;      // 日期，如 "2026-06-22"
    private Integer count;    // 练习总数
    private Integer correct;  // 正确数
}