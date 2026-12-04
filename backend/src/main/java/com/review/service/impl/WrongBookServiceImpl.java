package com.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.review.entity.PracticeDetail;
import com.review.entity.PracticeSession;
import com.review.mapper.PracticeDetailMapper;
import com.review.mapper.PracticeSessionMapper;
import com.review.service.WrongBookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WrongBookServiceImpl implements WrongBookService {

    private final PracticeDetailMapper detailMapper;
    private final PracticeSessionMapper sessionMapper;

    /**
     * ✅ 获取用户所有错题（所有会话）
     */
    @Override
    public List<PracticeDetail> getWrongQuestionsByUser(Long userId) {
        // 1. 获取该用户所有已完成的会话
        QueryWrapper<PracticeSession> sessionWrapper = new QueryWrapper<>();
        sessionWrapper.eq("user_id", userId)
                .eq("status", "completed");
        List<PracticeSession> sessions = sessionMapper.selectList(sessionWrapper);

        if (sessions.isEmpty()) {
            log.info("用户 {} 没有已完成练习", userId);
            return new ArrayList<>();
        }

        // 2. 收集所有会话ID
        List<Long> sessionIds = sessions.stream()
                .map(PracticeSession::getId)
                .toList();

        // 3. 查询所有会话中答错的题目
        QueryWrapper<PracticeDetail> detailWrapper = new QueryWrapper<>();
        detailWrapper.in("session_id", sessionIds)
                .eq("is_correct", false)
                .orderByDesc("create_time");
        List<PracticeDetail> wrongDetails = detailMapper.selectList(detailWrapper);

        log.info("用户 {} 共有 {} 道错题", userId, wrongDetails.size());
        return wrongDetails;
    }

    /**
     * ✅ 清空用户错题（删除所有错题记录，或标记为已复习）
     * 此处物理删除所有错题记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearWrongQuestions(Long userId) {
        // 获取所有错题ID
        List<PracticeDetail> wrongs = getWrongQuestionsByUser(userId);
        if (wrongs.isEmpty()) {
            log.info("用户 {} 没有错题需要清空", userId);
            return;
        }

        List<Long> ids = wrongs.stream()
                .map(PracticeDetail::getId)
                .toList();
        int deleted = detailMapper.deleteBatchIds(ids);
        log.info("用户 {} 清空了 {} 道错题", userId, deleted);
    }

    /**
     * ✅ 获取用户错题数量
     */
    @Override
    public int getWrongCount(Long userId) {
        List<PracticeDetail> wrongs = getWrongQuestionsByUser(userId);
        return wrongs.size();
    }
}