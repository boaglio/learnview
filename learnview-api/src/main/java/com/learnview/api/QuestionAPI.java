package com.learnview.api;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learnview.LearnViewApplication;
import com.learnview.domain.Question;
import com.learnview.dto.NewQuestion;
import com.learnview.repo.QuestionRepository;
import com.learnview.util.IdManager;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = { LearnViewApplication.HTTP_ORIGINS1, LearnViewApplication.HTTP_ORIGINS2 })
public class QuestionAPI {

    private static final Logger log = LoggerFactory.getLogger(QuestionAPI.class);

    private final QuestionRepository questionRepository;

    public QuestionAPI(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @GetMapping("/question/")
    public long count() {
        return questionRepository.count();
    }

    @GetMapping("/question/exam/{exam}")
    public long countByExam(@PathVariable String exam) {
        return questionRepository.countByExam(exam);
    }

    @GetMapping("/question/category/{category}")
    public long countByCategory(@PathVariable String category) {
        return questionRepository.countByCategory(category);
    }

    @GetMapping("/question/category/{category}/subcategory/{subcategory}/")
    public long countByCategoryAndSubcategory(@PathVariable String category, @PathVariable String subcategory) {
        return questionRepository.countByCategoryAndSubcategory(category, subcategory);
    }

    @GetMapping("/question/{id}")
    public Question findById(@PathVariable String id) {
        return questionRepository.findById(id).orElse(null);
    }

    @GetMapping("/questions/exam/{exam}")
    public List<Question> findByExam(@PathVariable String exam) {
        return questionRepository.findByExamOrderByIdAsc(exam);
    }

    @PostMapping("/question/new")
    public Question newQuestion(@RequestBody NewQuestion newQuestion) {

        log.info("Received: {}", newQuestion);

        if (newQuestion.exam() == null || newQuestion.exam().isBlank())
            return newQuestion.toQuestion(null);

        // get next id for this exam
        Question lastQuestion = questionRepository.findTopByExamOrderByIdDesc(newQuestion.exam());
        String nextId = lastQuestion == null ? newQuestion.exam() + "-001"
                : IdManager.getNext(lastQuestion.exam(), lastQuestion.id());
        log.info("Next ID: {}", nextId);

        // return saved JSON question
        return questionRepository.save(newQuestion.toQuestion(nextId));
    }

}
