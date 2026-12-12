package com.learnview.api;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learnview.LearnViewApplication;
import com.learnview.dto.Exam;
import com.learnview.repo.QuestionRepository;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = { LearnViewApplication.HTTP_ORIGINS1, LearnViewApplication.HTTP_ORIGINS2 })
public class ExamAPI {

    private final QuestionRepository questionRepository;

    public ExamAPI(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @GetMapping("/exams")
    public List<Exam> findExams() {
        // one entry per exam, even when its questions use different categories
        Map<String, String> categoryByExam = new TreeMap<>();
        questionRepository.findAll().forEach(q -> categoryByExam.putIfAbsent(q.exam(), q.category()));
        return categoryByExam.entrySet().stream().map(e -> new Exam(e.getKey(), e.getValue())).toList();
    }

}
