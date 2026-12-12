package com.learnview;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.learnview.api.TestAPI;
import com.learnview.domain.Option;
import com.learnview.domain.Question;
import com.learnview.dto.Answer;
import com.learnview.dto.NewTestRequest;
import com.learnview.dto.RunningTest;
import com.learnview.dto.TestResultRequest;
import com.learnview.dto.TestResults;
import com.learnview.repo.QuestionRepository;
import com.learnview.repo.TestRepository;

/** The whole test-taking flow against in-memory repositories. */
class TestFlowTest {

    private final Map<String, com.learnview.domain.Test> saved = new HashMap<>();
    private TestAPI api;

    private static Question question(String id, String... correct) {
        List<String> right = List.of(correct);
        List<Option> options = List.of("a", "b", "c").stream()
                .map(t -> new Option(t, right.contains(t), right.contains(t), "why " + t)).toList();
        return new Question(id, "Java", null, "x", "Question " + id, null, options, null, "explained", null);
    }

    @BeforeEach
    void setUp() {
        List<Question> all = List.of(question("x-001", "a"), question("x-002", "b", "c"), question("x-003", "c"));
        QuestionRepository questions = repo(QuestionRepository.class, (name, args) -> switch (name) {
            case "findByExamOrderByIdAsc" -> "x".equals(args[0]) ? all : List.of();
            default -> throw new UnsupportedOperationException(name);
        });
        TestRepository tests = repo(TestRepository.class, (name, args) -> switch (name) {
            case "save" -> {
                com.learnview.domain.Test t = (com.learnview.domain.Test) args[0];
                if (t.getId() == null)
                    t.setId("t" + (saved.size() + 1));
                saved.put(t.getId(), t);
                yield t;
            }
            case "findById" -> Optional.ofNullable(saved.get((String) args[0]));
            default -> throw new UnsupportedOperationException(name);
        });
        api = new TestAPI(questions, tests);
    }

    private interface Handler {
        Object call(String method, Object[] args);
    }

    /** A repository that answers only the methods the test needs (no Mockito agent needed). */
    private static <T> T repo(Class<T> type, Handler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type },
                (proxy, method, args) -> handler.call(method.getName(), args)));
    }

    private static List<Option> pick(Question q, String... texts) {
        List<String> chosen = List.of(texts);
        return q.options().stream().map(o -> new Option(o.option(), chosen.contains(o.option()), null, null)).toList();
    }

    private static String[] rightFor(String id) {
        return switch (id) {
            case "x-001" -> new String[] { "a" };
            case "x-002" -> new String[] { "b", "c" };
            default -> new String[] { "c" };
        };
    }

    @Test
    void takeResumeGoBackAndGrade() {
        RunningTest first = api.newTest(new NewTestRequest("  Ann ", "x"));
        String id = first.test().getId();
        assertThat(first.position()).isEqualTo(1);
        assertThat(first.test().getUsername()).isEqualTo("Ann");
        assertThat(first.question().options()).allSatisfy(o -> assertThat(o.correct()).isNull());

        // answer 1 right, then resume: the next unanswered question comes back
        RunningTest second = api.updateTest(new Answer(id, first.question().id(),
                pick(first.question(), rightFor(first.question().id())), 1, null));
        assertThat(second.position()).isEqualTo(2);
        assertThat(api.getQuestion(new TestResultRequest(id, null)).question().id()).isEqualTo(second.question().id());

        // answer 2 wrong, go back to 1: its answer is still selected, progress is kept
        api.updateTest(new Answer(id, second.question().id(), pick(second.question()), 2, null));
        RunningTest back = api.getQuestion(new TestResultRequest(id, "1"));
        assertThat(back.question().options()).filteredOn(Option::selected).extracting(Option::option)
                .containsExactly(rightFor(first.question().id()));
        assertThat(api.getQuestion(new TestResultRequest(id, null)).position()).isEqualTo(3);

        // results are hidden until the test is over
        assertThat(api.getResults(new TestResultRequest(id, "1")).msg()).isNotNull();

        // a wrong question id for the position is refused
        assertThat(api.updateTest(new Answer(id, "nope", List.of(), 3, null)).msg()).isNotNull();

        // fix answer 2, answer 3: graded 3/3
        api.updateTest(new Answer(id, second.question().id(),
                pick(second.question(), rightFor(second.question().id())), 2, null));
        RunningTest third = api.getQuestion(new TestResultRequest(id, "3"));
        assertThat(third.choose()).isEqualTo(rightFor(third.question().id()).length);
        RunningTest done = api.updateTest(new Answer(id, third.question().id(),
                pick(third.question(), rightFor(third.question().id())), 3, null));
        assertThat(done.question()).isNull();
        assertThat(done.test().isCompleted()).isTrue();
        assertThat(done.test().getCorrect()).isEqualTo(3);

        // after the end: no more answers, results with the user's answer and the correct options
        assertThat(api.getQuestion(new TestResultRequest(id, "1")).test().isCompleted()).isTrue();
        TestResults r = api.getResults(new TestResultRequest(id, "2"));
        assertThat(r.msg()).isNull();
        assertThat(r.answer().correct()).isTrue();
        assertThat(r.question().explanation()).isEqualTo("explained");
    }

    @Test
    void unansweredQuestionsCountAsWrong() {
        RunningTest first = api.newTest(new NewTestRequest("Bob", "x"));
        String id = first.test().getId();
        RunningTest last = api.getQuestion(new TestResultRequest(id, "3"));
        RunningTest done = api.updateTest(new Answer(id, last.question().id(),
                pick(last.question(), rightFor(last.question().id())), 3, null));
        assertThat(done.test().getCorrect()).isEqualTo(1);
        assertThat(api.getResults(new TestResultRequest(id, "1")).answer()).isNull();
    }

    @Test
    void testTimeIsSentWithItsZone() {
        // the API may run in UTC while the browser is not: the time must say which zone it is in
        RunningTest run = api.newTest(new NewTestRequest("Ann", "x"));
        String json = tools.jackson.databind.json.JsonMapper.builder().build().writeValueAsString(run.test());
        assertThat(json).containsPattern("\"when\":\"[0-9T:.-]+Z\"");
    }

    @Test
    void badRequests() {
        assertThat(api.newTest(new NewTestRequest(" ", "x")).msg()).contains("username");
        assertThat(api.newTest(new NewTestRequest("Ann", "none")).msg()).contains("no questions");
        assertThat(api.getQuestion(new TestResultRequest("missing", null)).msg()).contains("invalid");
    }

}
