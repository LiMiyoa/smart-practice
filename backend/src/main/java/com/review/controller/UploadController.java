package com.review.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.review.dto.ApiResponse;
import com.review.entity.Document;
import com.review.entity.Question;
import com.review.mapper.DocumentMapper;
import com.review.mapper.QuestionMapper;
import com.review.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final QuestionService questionService;
    private final DocumentMapper documentMapper;
    private final QuestionMapper questionMapper;

    @PostMapping("/word")
    public ApiResponse<Integer> uploadWord(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subject", defaultValue = "未分类") String subject) {

        try {
            Document doc = new Document();
            doc.setTitle(file.getOriginalFilename());
            doc.setFileName(file.getOriginalFilename());
            doc.setFilePath("");
            doc.setSubject(subject);
            doc.setQuestionCount(0);
            doc.setUserId(1L);
            doc.setUploadTime(LocalDateTime.now());
            documentMapper.insert(doc);

            List<Question> questions = questionService.parseAndSaveWord(file, doc.getId());

            doc.setQuestionCount(questions.size());
            documentMapper.updateById(doc);

            return ApiResponse.success(questions.size());
        } catch (Exception e) {
            return ApiResponse.error("上传失败：" + e.getMessage());
        }
    }

    @GetMapping("/subjects")
    public ApiResponse<List<String>> getSubjects() {
        List<String> subjects = documentMapper.getDistinctSubjects();
        return ApiResponse.success(subjects);
    }

    @DeleteMapping("/subject")
    public ApiResponse<Integer> deleteBySubject(@RequestParam String subject) {
        QueryWrapper<Document> docWrapper = new QueryWrapper<>();
        docWrapper.eq("subject", subject);
        List<Document> docs = documentMapper.selectList(docWrapper);

        if (docs.isEmpty()) {
            return ApiResponse.error("未找到科目: " + subject);
        }

        List<Long> docIds = docs.stream().map(Document::getId).toList();

        QueryWrapper<Question> qWrapper = new QueryWrapper<>();
        qWrapper.in("doc_id", docIds);
        int deleted = questionMapper.delete(qWrapper);

        documentMapper.delete(docWrapper);

        return ApiResponse.success(deleted);
    }

    @DeleteMapping("/document/{docId}")
    public ApiResponse<Integer> deleteByDocument(@PathVariable Long docId) {
        QueryWrapper<Question> qWrapper = new QueryWrapper<>();
        qWrapper.eq("doc_id", docId);
        int deleted = questionMapper.delete(qWrapper);

        documentMapper.deleteById(docId);

        return ApiResponse.success(deleted);
    }

    @DeleteMapping("/all")
    public ApiResponse<String> deleteAll() {
        questionMapper.delete(null);
        documentMapper.delete(null);
        return ApiResponse.success("已清空所有题目和文档");
    }
}