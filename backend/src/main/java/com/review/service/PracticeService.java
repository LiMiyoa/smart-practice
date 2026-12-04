package com.review.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.review.dto.DailyStatDTO;
import com.review.dto.KnowledgeStatDTO;
import com.review.dto.SessionDTO;
import com.review.entity.PracticeDetail;
import com.review.entity.PracticeSession;

import java.util.List;
import java.util.Map;

public interface PracticeService {
    PracticeSession startPractice(Long userId);
    PracticeDetail submitAnswer(Long sessionId, Long questionId, String answer);
    PracticeSession finishPractice(Long sessionId);
    Map<String, Object> getPracticeStats(Long userId);
    List<PracticeDetail> getWrongQuestions(Long userId);
    List<PracticeDetail> getAllWrongQuestions(Long userId);

    // ===== 新增统计接口 =====
    List<DailyStatDTO> getDailyStats(Long userId, int days);
    List<KnowledgeStatDTO> getKnowledgeStats(Long userId);
    IPage<PracticeSession> getSessionsByUser(Long userId, int page, int size);
    List<Map<String, Object>> getAllWrongQuestionsWithDetail(Long userId);
}
