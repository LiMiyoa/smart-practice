package com.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.review.entity.Question;
import com.review.mapper.QuestionMapper;
import com.review.service.QuestionService;
import com.review.utils.WordParserUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@Slf4j
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Question> parseAndSaveWord(MultipartFile file, Long docId) throws Exception {
        List<Question> questions = WordParserUtil.parseQuestions(file);
        questions.forEach(q -> q.setDocId(docId));
        saveBatch(questions);
        log.info("成功解析并保存 {} 道题目", questions.size());
        return questions;
    }

    @Override
    public List<Question> getRandomQuestions(int count) {
        QueryWrapper<Question> wrapper = new QueryWrapper<>();
        wrapper.orderBy(true, true, "RAND()").last("LIMIT " + count);
        return list(wrapper);
    }

    @Override
    public List<Question> getQuestionsByDocId(Long docId) {
        return baseMapper.findByDocId(docId);
    }

    // 新增实现
    @Override
    public List<Question> getRandomQuestionsBySubject(int count, String subject) {
        return baseMapper.getRandomQuestionsBySubject(count, subject);
    }
}