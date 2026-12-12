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
import com.learnview.domain.Option;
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
        if (request.exam() == null || request.exam().isBlank())
            return RunningTest.error("[exam] parameter missing");
        if (request.username() == null || request.username().isBlank())
            return RunningTest.error("[username] parameter missing");

        // get all questions
        List<Question> allQuestions = questionRepository.findByExamOrderByIdAsc(request.exam());
        if (allQuestions.isEmpty())
            return RunningTest.error("exam [" + request.exam() + "] has no questions");

        Test test = new Test(request.username().strip());
        test.setExam(request.exam());
        test.setOrder(SortQuestions.getRandomQuestions(allQuestions.size()));
        test.setTotal(allQuestions.size());
        test.setCorrect(0);

        testRepository.save(test);
        log.info("created test {} for {} - exam {} - question random order: {}", test.getId(), test.getUsername(),
                test.getExam(), test.getOrder());

        // return test + first question
        return questionFor(test, allQuestions, 1);
    }

    /**
     * A question of a test that is not completed yet, with the answer already
     * given to it, if any. Without a position it is the first question not
     * answered yet, to resume a test.
     */
    @PostMapping("/test/question")
    public RunningTest getQuestion(@RequestBody TestResultRequest request) {

        if (request.testID() == null)
            return RunningTest.error("[testID] parameter missing");

        Test test = testRepository.findById(request.testID()).orElse(null);
        if (test == null)
            return RunningTest.error("[testID] parameter invalid");
        if (test.isCompleted())
            return RunningTest.done(test.summary());

        int position = Math.min(test.getPosition() + 1, test.getTotal());
        if (request.position() != null) {
            try {
                position = Integer.parseInt(request.position());
            } catch (NumberFormatException nfe) {
                return RunningTest.error("[position] parameter invalid");
            }
        }
        if (position < 1 || position > test.getTotal())
            return RunningTest.error("[position] invalid value");

        return questionFor(test, questionRepository.findByExamOrderByIdAsc(test.getExam()), position);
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
        if (test.isCompleted())
            return RunningTest.done(test.summary());

        List<Question> allQuestions = questionRepository.findByExamOrderByIdAsc(test.getExam());

        // the answer must be for the question at that position
        if (!questionAt(allQuestions, test.getOrder(), position).id().equals(answer.questionID()))
            return RunningTest.error("[questionID] is not the question at position " + position);

        // save answer, replacing any previous answer to the same question
        test.getAnswers().removeIf(a -> a.questionID().equals(answer.questionID()));
        test.getAnswers().add(answer.toStored());
        // position = the furthest question answered, so going back does not lose progress
        test.setPosition(Math.max(test.getPosition(), position));

        if (position < test.getTotal()) {
            log.info("test {} answered position: {}", test.getId(), position);
            testRepository.save(test);
            return questionFor(test, allQuestions, position + 1);
        }

        // last question answered: grade the test
        log.info("test {} last question answered, grading", test.getId());
        Map<String, Question> questionMap = allQuestions.stream()
                .collect(Collectors.toMap(Question::id, Function.identity()));

        test.getAnswers().replaceAll(a -> {
            Question rightQuestion = questionMap.get(a.questionID());
            return a.withCorrect(rightQuestion != null && rightQuestion.isCorrectAnswer(a.options()));
        });
        test.setCorrect((int) test.getAnswers().stream().filter(a -> Boolean.TRUE.equals(a.correct())).count());
        test.setCompleted(true);
        testRepository.save(test);

        return RunningTest.done(test.summary());
    }

    /** The question at a position, as the test-taker sees it, plus the test without order or score. */
    private static RunningTest questionFor(Test test, List<Question> allQuestions, int position) {
        Question question = questionAt(allQuestions, test.getOrder(), position);
        List<Option> previous = test.getAnswers().stream().filter(a -> a.questionID().equals(question.id()))
                .findFirst().map(Answer::options).orElse(null);
        Test summary = test.summary();
        summary.setCorrect(null);
        return RunningTest.at(question.forTest(previous), summary, position, question.correctCount());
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
        // answers are only shown once the test is over
        if (!test.isCompleted())
            return TestResults.error("test is not completed yet");

        List<Question> allQuestions = questionRepository.findByExamOrderByIdAsc(test.getExam());
        Question storedQuestion = questionAt(allQuestions, test.getOrder(), position);

        // the user's answer to this question, if any
        Answer userAnswer = test.getAnswers().stream().filter(a -> a.questionID().equals(storedQuestion.id()))
                .findFirst().orElse(null);

        return new TestResults(null, test.getId(), test.getUsername(), test.getExam(), test.getWhen(),
                test.getCorrect(), test.getTotal(), position, storedQuestion, userAnswer);
    }

}
