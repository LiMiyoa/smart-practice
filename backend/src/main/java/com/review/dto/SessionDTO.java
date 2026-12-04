package com.review.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SessionDTO {
    private Long id;
    private LocalDateTime startTime;
    private Integer totalCount;
    private Integer correctCount;
    private Double accuracy;
}