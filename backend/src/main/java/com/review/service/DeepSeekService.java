package com.review.service;

import java.util.Map;

public interface DeepSeekService {
    Map<String, Object> gradeSubjective(String question, String standardAnswer, String studentAnswer);
    Map<String, Object> generateAnalysis(String question, String answer);
}