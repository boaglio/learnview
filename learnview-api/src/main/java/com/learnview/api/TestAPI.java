package com.learnview.api;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learnview.LearnViewApplication;
import com.learnview.domain.Question;
import com.learnview.domain.Test;
import com.learnview.dto.Answer;
import com.learnview.dto.NewTestRequest;
import com.learnview.dto.RunningTest;
import com.learnview.dto.TestResultRequest;
import com.learnview.dto.TestResults;
import com.learnview.repo.QuestionRepository;
import com.learnview.repo.TestRepository;
import com.learnview.util.SortQuestions;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = { LearnViewApplication.HTTP_ORIGINS1, LearnViewApplication.HTTP_ORIGINS2 })
public class TestAPI {

    private static final Logger log = LoggerFactory.getLogger(TestAPI.class);

    private final QuestionRepository questionRepository;
    private final TestRepository     testRepository;

    public TestAPI(QuestionRepository questionRepository, TestRepository testRepository) {
        this.questionRepository = questionRepository;
        this.testRepository = testRepository;
    }

    @GetMapping("/tests")
    public List<Test> findTests() {
        return testRepository.findAllByOrderByWhenDesc().stream().map(Test::summary).toList();
    }

    @PostMapping("/test")
    public RunningTest newTest(@RequestBody NewTestRequest request) {

        // validate input
        if (request.exam() == null)
            return RunningTest.error("[exam] parameter missing");
        if (request.username() == null)
            return RunningTest.error("[username] parameter missing");

        // get all questions
        List<Question> allQuestions = questionRepository.findByExamOrderByIdAsc(request.exam());
        if (allQuestions.isEmpty())
            return RunningTest.error("exam [" + request.exam() + "] has no questions");

        Test test = new Test(request.username());
        test.setExam(request.exam());
        test.setOrder(SortQuestions.getRandomQuestions(allQuestions.size()));
        test.setTotal(allQuestions.size());
        test.setCorrect(0);

        testRepository.save(test);
        log.info("created test {} for {} - exam {} - question random order: {}", test.getId(), test.getUsername(),
                test.getExam(), test.getOrder());

        Question firstQuestion = questionAt(allQuestions, test.getOrder(), 1).forTest();

        // do not expose order/score to the client
        test.setOrder(null);
        test.setCorrect(null);
        test.setAnswers(null);

        // return test + first question
        return new RunningTest(null, firstQuestion, test);
    }

    @PostMapping("/test/next-question")
    public RunningTest updateTest(@RequestBody Answer answer) {

        // validate input
        if (answer.testID() == null)
            return RunningTest.error("[testID] parameter missing");
        if (answer.questionID() == null)
            return RunningTest.error("[questionID] parameter missing");
        if (answer.position() == null)
            return RunningTest.error("[position] parameter missing");
        if (answer.options() == null)
            return RunningTest.error("[options] parameter missing");

        int position = answer.position();

        Test test = testRepository.findById(answer.testID()).orElse(null);
        if (test == null)
            return RunningTest.error("[testID] parameter invalid");
        if (position < 1 || position > test.getTotal())
            return RunningTest.error("[position] invalid value");

        Question nextQuestion = null;

        if (!test.isCompleted()) {

            List<Question> allQuestions = questionRepository.findByExamOrderByIdAsc(test.getExam());

            // save answer, replacing any previous answer to the same question
            test.getAnswers().removeIf(a -> a.questionID().equals(answer.questionID()));
            test.getAnswers().add(answer.toStored());
            test.setPosition(position);

            int lastQuestion = test.getTotal();
            if (lastQuestion == position) {
                log.info("last question: {} position: {}", lastQuestion, position);
                // grade the test
                Map<String, Question> questionMap = allQuestions.stream()
                        .collect(Collectors.toMap(Question::id, Function.identity()));

                test.getAnswers().replaceAll(a -> {
                    Question rightQuestion = questionMap.get(a.questionID());
                    return a.withCorrect(rightQuestion != null && rightQuestion.isCorrectAnswer(a.options()));
                });
                test.setCorrect((int) test.getAnswers().stream().filter(a -> Boolean.TRUE.equals(a.correct())).count());
                test.setCompleted(true);

                testRepository.save(test);

            } else {

                log.info("current position: {}", position);
                nextQuestion = questionAt(allQuestions, test.getOrder(), position + 1).forTest();
                testRepository.save(test);

                test.setCorrect(null);
                test.setAnswers(null);
            }
        }

        test.setOrder(null);

        return new RunningTest(null, nextQuestion, test);
    }

    /** The question at the given (1-based) test position. */
    private static Question questionAt(List<Question> allQuestions, List<Integer> order, int position) {
        int pos = order.get(position - 1);
        return allQuestions.get(pos - 1);
    }

    @PostMapping("/test/results")
    public TestResults getResults(@RequestBody TestResultRequest request) {

        // validate input
        if (request.testID() == null)
            return TestResults.error("[testID] parameter missing");

        int position = 1;
        if (request.position() != null) {
            try {
                position = Integer.parseInt(request.position());
            } catch (NumberFormatException nfe) {
                return TestResults.error("[position] parameter invalid");
            }
        }

        Test test = testRepository.findById(request.testID()).orElse(null);
        if (test == null)
            return TestResults.error("[testID] parameter invalid");
        if (position < 1 || position > test.getTotal())
            return TestResults.error("[position] parameter invalid");

        List<Question> allQuestions = questionRepository.findByExamOrderByIdAsc(test.getExam());
        Question storedQuestion = questionAt(allQuestions, test.getOrder(), position);

        // the user's answer to this question, if any
        Answer userAnswer = test.getAnswers().stream().filter(a -> a.questionID().equals(storedQuestion.id()))
                .findFirst().orElse(null);

        return new TestResults(null, test.getId(), test.getUsername(), test.getExam(), test.getWhen(),
                test.getCorrect(), test.getTotal(), position, storedQuestion, userAnswer);
    }

}
