package com.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.review.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    @Select("SELECT * FROM questions WHERE doc_id = #{docId}")
    List<Question> findByDocId(Long docId);

    @Select("SELECT * FROM questions WHERE type = 'subjective' ORDER BY RAND() LIMIT #{limit}")
    List<Question> getRandomSubjective(int limit);

    /**
     * 按科目随机抽题
     */
    @Select("SELECT q.* FROM questions q " +
            "INNER JOIN documents d ON q.doc_id = d.id " +
            "WHERE d.subject = #{subject} " +
            "ORDER BY RAND() " +
            "LIMIT #{count}")
    List<Question> getRandomQuestionsBySubject(@Param("count") int count, @Param("subject") String subject);
}