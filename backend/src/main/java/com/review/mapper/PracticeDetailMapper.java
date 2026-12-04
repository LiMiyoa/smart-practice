package com.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.review.dto.DailyStatDTO;
import com.review.dto.KnowledgeStatDTO;
import com.review.entity.PracticeDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PracticeDetailMapper extends BaseMapper<PracticeDetail> {

    @Select("SELECT * FROM practice_details WHERE session_id = #{sessionId} AND is_correct = false")
    List<PracticeDetail> findWrongDetailsBySessionId(Long sessionId);

    /**
     * ✅ 修复：通过 session_id 关联 practice_sessions 查询 user_id
     */
    @Select("SELECT DATE(d.create_time) as date, " +
            "COUNT(*) as count, " +
            "SUM(CASE WHEN d.is_correct = 1 THEN 1 ELSE 0 END) as correct " +
            "FROM practice_details d " +
            "INNER JOIN practice_sessions s ON d.session_id = s.id " +
            "WHERE s.user_id = #{userId} " +
            "AND d.create_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE(d.create_time) " +
            "ORDER BY date ASC")
    List<DailyStatDTO> getDailyStats(@Param("userId") Long userId, @Param("days") int days);

    /**
     * ✅ 修复：通过 session_id 关联 practice_sessions 查询 user_id
     */
    @Select("SELECT COALESCE(q.knowledge_point, '未分类') as name, " +
            "ROUND(AVG(CASE WHEN d.is_correct = 1 THEN 100 ELSE 0 END)) as value " +
            "FROM practice_details d " +
            "INNER JOIN practice_sessions s ON d.session_id = s.id " +
            "LEFT JOIN questions q ON d.question_id = q.id " +
            "WHERE s.user_id = #{userId} " +
            "GROUP BY COALESCE(q.knowledge_point, '未分类') " +
            "HAVING COUNT(*) >= 3 " +
            "ORDER BY value DESC")
    List<KnowledgeStatDTO> getKnowledgeStats(@Param("userId") Long userId);

    /**
     * 获取用户所有错题，关联题目内容
     */
    @Select("SELECT d.id, d.session_id, d.question_id, d.user_answer, d.is_correct, " +
            "d.ai_score, d.ai_comment, d.create_time, " +
            "q.content, q.options, q.answer, q.analysis, q.knowledge_point " +
            "FROM practice_details d " +
            "LEFT JOIN questions q ON d.question_id = q.id " +
            "WHERE d.session_id IN (SELECT id FROM practice_sessions WHERE user_id = #{userId} AND status = 'completed') " +
            "AND d.is_correct = false " +
            "ORDER BY d.create_time DESC")
    List<Map<String, Object>> getAllWrongQuestionsWithDetail(@Param("userId") Long userId);
}