package com.review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.review.entity.Question;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface QuestionService extends IService<Question> {
    List<Question> parseAndSaveWord(MultipartFile file, Long docId) throws Exception;
    List<Question> getRandomQuestions(int count);
    List<Question> getQuestionsByDocId(Long docId);

    // 新增：按科目随机抽题
    List<Question> getRandomQuestionsBySubject(int count, String subject);
}