package com.review.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.review.dto.ApiResponse;
import com.review.dto.DailyStatDTO;
import com.review.dto.GradeRequest;
import com.review.dto.KnowledgeStatDTO;
import com.review.dto.PracticeSubmitDTO;
import com.review.entity.PracticeDetail;
import com.review.entity.PracticeSession;
import com.review.entity.Question;
import com.review.service.DeepSeekService;
import com.review.service.PracticeService;
import com.review.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/practice")
@RequiredArgsConstructor
@Slf4j
public class PracticeController {

    private final QuestionService questionService;
    private final PracticeService practiceService;
    private final DeepSeekService deepSeekService;

    @GetMapping("/random")
    public ApiResponse<List<Question>> getRandomQuestions(@RequestParam(defaultValue = "10") int count) {
        List<Question> questions = questionService.getRandomQuestions(count);
        return ApiResponse.success(questions);
    }

    @PostMapping("/grade")
    public ApiResponse<Map<String, Object>> gradeSubjective(@RequestBody GradeRequest request) {
        Map<String, Object> result = deepSeekService.gradeSubjective(
                request.getQuestion(),
                request.getStandardAnswer(),
                request.getStudentAnswer()
        );
        return ApiResponse.success(result);
    }

    @PostMapping("/submit")
    public ApiResponse<Map<String, Object>> submitPractice(@RequestBody PracticeSubmitDTO dto) {
        try {
            Long userId = getCurrentUserId();
            PracticeSession session = practiceService.startPractice(userId);

            int correctCount = 0;
            for (PracticeSubmitDTO.AnswerItem item : dto.getAnswers()) {
                PracticeDetail detail = practiceService.submitAnswer(
                        session.getId(),
                        item.getQuestionId(),
                        item.getUserAnswer()
                );
                if (Boolean.TRUE.equals(detail.getIsCorrect())) {
                    correctCount++;
                }
            }

            PracticeSession completed = practiceService.finishPractice(session.getId());
            Map<String, Object> result = Map.of(
                    "sessionId", completed.getId(),
                    "totalCount", completed.getTotalCount(),
                    "correctCount", completed.getCorrectCount(),
                    "accuracy", completed.getTotalCount() > 0 ?
                            (double) completed.getCorrectCount() / completed.getTotalCount() : 0.0
            );
            log.info("练习完成: sessionId={}, 正确率={}", completed.getId(), result.get("accuracy"));
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("提交练习失败", e);
            return ApiResponse.error("提交失败：" + e.getMessage());
        }
    }

    /**
     * 获取错题本（含题目内容）
     */
    @GetMapping("/wrong")
    public ApiResponse<List<Map<String, Object>>> getWrongQuestions() {
        Long userId = getCurrentUserId();
        List<Map<String, Object>> wrongs = practiceService.getAllWrongQuestionsWithDetail(userId);
        return ApiResponse.success(wrongs);
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats() {
        Long userId = getCurrentUserId();
        Map<String, Object> stats = practiceService.getPracticeStats(userId);
        return ApiResponse.success(stats);
    }

    // ===== 新增统计接口 =====

    /**
     * 获取用户每日练习统计（学习趋势图）
     */
    @GetMapping("/daily-stats")
    public ApiResponse<List<DailyStatDTO>> getDailyStats(@RequestParam(defaultValue = "7") int days) {
        Long userId = getCurrentUserId();
        List<DailyStatDTO> stats = practiceService.getDailyStats(userId, days);
        return ApiResponse.success(stats);
    }

    /**
     * 获取用户知识点掌握度统计（雷达图）
     */
    @GetMapping("/knowledge-stats")
    public ApiResponse<List<KnowledgeStatDTO>> getKnowledgeStats() {
        Long userId = getCurrentUserId();
        List<KnowledgeStatDTO> stats = practiceService.getKnowledgeStats(userId);
        if (stats == null || stats.isEmpty()) {
            // 返回一个占位数据，表示暂无数据
            KnowledgeStatDTO placeholder = new KnowledgeStatDTO();
            placeholder.setName("暂无数据");
            placeholder.setValue(0.0);
            stats = Arrays.asList(placeholder);
        }
        return ApiResponse.success(stats);
    }

    /**
     * 获取用户历史学习记录（表格）
     */
    @GetMapping("/sessions")
    public ApiResponse<Map<String, Object>> getSessions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        IPage<PracticeSession> pageResult = practiceService.getSessionsByUser(userId, page, size);

        // 转换为前端需要的格式
        List<Map<String, Object>> records = pageResult.getRecords().stream()
                .map(session -> {
                    Map<String, Object> item = new java.util.HashMap<>();
                    item.put("id", session.getId());
                    item.put("date", session.getStartTime());
                    item.put("total", session.getTotalCount());
                    item.put("correct", session.getCorrectCount());
                    item.put("rate", session.getTotalCount() > 0 ?
                            Math.round((double) session.getCorrectCount() / session.getTotalCount() * 100) : 0);
                    return item;
                })
                .toList();

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("records", records);
        result.put("total", pageResult.getTotal());
        result.put("current", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        result.put("pages", pageResult.getPages());

        return ApiResponse.success(result);
    }

    @PostMapping("/session/start")
    public ApiResponse<PracticeSession> startSession() {
        Long userId = getCurrentUserId();
        PracticeSession session = practiceService.startPractice(userId);
        return ApiResponse.success(session);
    }

    @PostMapping("/session/finish/{sessionId}")
    public ApiResponse<PracticeSession> finishSession(@PathVariable Long sessionId) {
        PracticeSession session = practiceService.finishPractice(sessionId);
        return ApiResponse.success(session);
    }

    // 临时方法：从上下文获取用户ID，实际应从 SecurityContext 获取
    private Long getCurrentUserId() {
        // TODO: 从 SecurityContextHolder 获取当前用户ID
        return 1L;
    }
    /**
     * 按科目随机抽题
     */
    @GetMapping("/random/by-subject")
    public ApiResponse<List<Question>> getRandomQuestionsBySubject(
            @RequestParam(defaultValue = "10") int count,
            @RequestParam String subject) {
        List<Question> questions = questionService.getRandomQuestionsBySubject(count, subject);
        return ApiResponse.success(questions);
    }

}