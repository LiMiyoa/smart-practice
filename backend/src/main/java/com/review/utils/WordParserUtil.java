package com.review.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.review.entity.Question;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Pattern;

public class WordParserUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static List<Question> parseQuestions(MultipartFile file) throws Exception {
        List<Question> questionList = new ArrayList<>();
        try (InputStream is = file.getInputStream(); XWPFDocument doc = new XWPFDocument(is)) {
            Question currentQ = null;
            String currentSection = null;
            List<String> optionLines = new ArrayList<>();

            for (XWPFParagraph para : doc.getParagraphs()) {
                String text = para.getText().trim();
                if (text.isEmpty()) continue;

                // 1. 检测大题标题
                if (text.matches("^#+\\s*第.*部分.*")) {
                    if (currentQ != null) {
                        finalizeQuestion(currentQ, optionLines);
                        questionList.add(currentQ);
                        currentQ = null;
                        optionLines.clear();
                    }
                    currentSection = text.replaceAll("^#+\\s*", "");
                    continue;
                }

                // 2. ✅ 先检测特殊标签：知识点、答案、解析（避免被误判为题干）
                // 知识点
                if (text.startsWith("知识点：") || text.contains("**知识点：")) {
                    if (currentQ != null) {
                        String knowledge = text.replaceAll("[**\\s]*知识点：", "").replaceAll("\\*", "").trim();
                        currentQ.setKnowledgePoint(knowledge);
                    }
                    continue;
                }

                // 答案
                if (text.contains("**答案：") || text.contains("答案：")) {
                    if (currentQ != null) {
                        String ans = text.replaceAll("[**\\s]*答案：", "").replaceAll("\\*", "").trim();
                        currentQ.setAnswer(ans);
                    }
                    continue;
                }

                // 解析
                if (text.startsWith("解析：") || text.contains("**解析：")) {
                    if (currentQ != null) {
                        String analysis = text.replaceAll("[**\\s]*解析：", "").replaceAll("\\*", "").trim();
                        currentQ.setAnalysis(analysis);
                    }
                    continue;
                }

                // 3. 检测选项（A. B. C. D.）
                if (Pattern.matches("^[A-D][.、）]\\s*.*", text)) {
                    if (currentQ != null) {
                        optionLines.add(text);
                    }
                    continue;
                }

                // 4. ✅ 检测题干（以 ** 开头且不是特殊标签，或者以数字开头）
                boolean isQuestionStart = (text.startsWith("**") && !text.startsWith("**答案") && !text.startsWith("**解析") && !text.contains("**知识点"))
                        || text.matches("^\\d+[.、）]\\s*.*");
                if (isQuestionStart) {
                    if (currentQ != null) {
                        finalizeQuestion(currentQ, optionLines);
                        questionList.add(currentQ);
                        optionLines.clear();
                    }
                    currentQ = new Question();
                    currentQ.setSection(currentSection);
                    String content = text.replaceAll("^\\*\\*", "").trim();
                    currentQ.setContent(content);
                    currentQ.setType("single_choice");
                    continue;
                }

                // 5. 其他文本拼接到当前题干的后面（支持多行题干）
                if (currentQ != null) {
                    if (currentQ.getContent() != null) {
                        currentQ.setContent(currentQ.getContent() + " " + text);
                    } else {
                        currentQ.setContent(text);
                    }
                }
            }

            if (currentQ != null) {
                finalizeQuestion(currentQ, optionLines);
                questionList.add(currentQ);
            }
        }
        return questionList;
    }

    private static void finalizeQuestion(Question q, List<String> optionLines) {
        if (optionLines.isEmpty()) {
            q.setType("subjective");
            q.setOptions("{}");
        } else {
            Map<String, String> optionMap = new LinkedHashMap<>();
            for (String line : optionLines) {
                String letter = line.substring(0, line.indexOf(".")).trim();
                String content = line.substring(line.indexOf(".") + 1).trim();
                optionMap.put(letter, content);
            }
            try {
                q.setOptions(objectMapper.writeValueAsString(optionMap));
            } catch (Exception e) {
                q.setOptions("{}");
            }
        }
    }
}