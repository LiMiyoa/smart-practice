package com.review.dto;

import lombok.Data;

@Data
public class GradeRequest {
    private String question;
    private String standardAnswer;
    private String studentAnswer;
}