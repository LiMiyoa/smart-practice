package com.review.service;

import com.review.entity.PracticeDetail;
import java.util.List;

public interface WrongBookService {
    List<PracticeDetail> getWrongQuestionsByUser(Long userId);
    void clearWrongQuestions(Long userId);
    int getWrongCount(Long userId);
}
