package com.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.review.dto.DailyStatDTO;
import com.review.dto.KnowledgeStatDTO;
import com.review.entity.PracticeDetail;
import com.review.entity.PracticeSession;
import com.review.entity.Question;
import com.review.mapper.PracticeDetailMapper;
import com.review.mapper.PracticeSessionMapper;
import com.review.mapper.QuestionMapper;
import com.review.service.PracticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PracticeServiceImpl implements PracticeService {

    private final PracticeSessionMapper sessionMapper;
    private final PracticeDetailMapper detailMapper;
    private final QuestionMapper questionMapper;

    @Override
    public PracticeSession startPractice(Long userId) {
        PracticeSession session = new PracticeSession();
        session.setUserId(userId);
        session.setStartTime(LocalDateTime.now());
        session.setStatus("ongoing");
        session.setTotalCount(0);
        session.setCorrectCount(0);
        sessionMapper.insert(session);
        return session;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PracticeDetail submitAnswer(Long sessionId, Long questionId, String answer) {
        Question question = questionMapper.selectById(questionId);
        PracticeDetail detail = new PracticeDetail();
        detail.setSessionId(sessionId);
        detail.setQuestionId(questionId);
        detail.setUserAnswer(answer);

        // 选择题自动判对错
        if ("single_choice".equals(question.getType()) || "judgment".equals(question.getType())) {
            boolean isCorrect = answer != null && answer.equalsIgnoreCase(question.getAnswer());
            detail.setIsCorrect(isCorrect);
        }

        detailMapper.insert(detail);

        // 更新会话统计
        PracticeSession session = sessionMapper.selectById(sessionId);
        session.setTotalCount(session.getTotalCount() + 1);
        if (Boolean.TRUE.equals(detail.getIsCorrect())) {
            session.setCorrectCount(session.getCorrectCount() + 1);
        }
        sessionMapper.updateById(session);

        return detail;
    }

    @Override
    public PracticeSession finishPractice(Long sessionId) {
        PracticeSession session = sessionMapper.selectById(sessionId);
        session.setEndTime(LocalDateTime.now());
        session.setStatus("completed");
        sessionMapper.updateById(session);
        return session;
    }

    @Override
    public Map<String, Object> getPracticeStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        QueryWrapper<PracticeSession> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("status", "completed");
        List<PracticeSession> sessions = sessionMapper.selectList(wrapper);

        int totalQuestions = 0;
        int totalCorrect = 0;
        for (PracticeSession session : sessions) {
            totalQuestions += session.getTotalCount();
            totalCorrect += session.getCorrectCount();
        }

        stats.put("totalSessions", sessions.size());
        stats.put("totalQuestions", totalQuestions);
        stats.put("totalCorrect", totalCorrect);
        stats.put("accuracy", totalQuestions > 0 ? (double) totalCorrect / totalQuestions : 0.0);
        return stats;
    }

    @Override
    public List<PracticeDetail> getWrongQuestions(Long userId) {
        QueryWrapper<PracticeSession> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("status", "completed")
                .orderByDesc("start_time").last("LIMIT 1");
        PracticeSession session = sessionMapper.selectOne(wrapper);
        if (session == null) return new ArrayList<>();
        return detailMapper.findWrongDetailsBySessionId(session.getId());
    }

    @Override
    public List<PracticeDetail> getAllWrongQuestions(Long userId) {
        QueryWrapper<PracticeSession> sessionWrapper = new QueryWrapper<>();
        sessionWrapper.eq("user_id", userId).eq("status", "completed");
        List<PracticeSession> sessions = sessionMapper.selectList(sessionWrapper);

        if (sessions.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> sessionIds = sessions.stream()
                .map(PracticeSession::getId)
                .toList();

        QueryWrapper<PracticeDetail> detailWrapper = new QueryWrapper<>();
        detailWrapper.in("session_id", sessionIds)
                .eq("is_correct", false)
                .orderByDesc("create_time");
        return detailMapper.selectList(detailWrapper);
    }

    // ===== 新增统计接口实现 =====

    @Override
    public List<DailyStatDTO> getDailyStats(Long userId, int days) {
        return detailMapper.getDailyStats(userId, days);
    }

    @Override
    public List<KnowledgeStatDTO> getKnowledgeStats(Long userId) {
        return detailMapper.getKnowledgeStats(userId);
    }

    @Override
    public IPage<PracticeSession> getSessionsByUser(Long userId, int page, int size) {
        Page<PracticeSession> pageParam = new Page<>(page, size);
        return sessionMapper.selectPageByUserId(pageParam, userId);
    }

    @Override
    public List<Map<String, Object>> getAllWrongQuestionsWithDetail(Long userId) {
        return detailMapper.getAllWrongQuestionsWithDetail(userId);
    }
}
