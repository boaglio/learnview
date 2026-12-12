package com.learnview;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.learnview.domain.Option;
import com.learnview.domain.Question;
import com.learnview.dto.NewQuestion;
import com.learnview.util.IdManager;

class QuestionLogicTest {

    private static Option option(String text, Boolean correct, Boolean selected) {
        return new Option(text, selected, correct, null);
    }

    private static Question question() {
        return new Question("x-001", null, null, "x", null, null,
                List.of(option("a", false, null), option("b", true, null), option("c", true, null)), null, null, null);
    }

    @Test
    void correctAnswerIgnoresOrderAndUnselectedNulls() {
        assertThat(question().isCorrectAnswer(List.of(option("c", null, true), option("a", null, null),
                option("b", null, true)))).isTrue();
    }

    @Test
    void partialOrExtraSelectionIsWrong() {
        assertThat(question().isCorrectAnswer(List.of(option("b", null, true)))).isFalse();
        assertThat(question().isCorrectAnswer(
                List.of(option("a", null, true), option("b", null, true), option("c", null, true)))).isFalse();
        assertThat(question().isCorrectAnswer(null)).isFalse();
    }

    @Test
    void newQuestionKeepsTextExplanationAndSplitsTags() {
        NewQuestion nq = new NewQuestion("Java", "enum", "1Z0-819", "enum, easy;hard  java", "What?", null,
                "yes", null, "true",
                "no", null, null,
                "", null, "true",
                null, null, null,
                null, null, null,
                "Because.", null, null);

        Question q = nq.toQuestion("1Z0-819-010");

        assertThat(q.id()).isEqualTo("1Z0-819-010");
        assertThat(q.text()).isEqualTo("What?");
        assertThat(q.explanation()).isEqualTo("Because.");
        assertThat(q.tags()).containsExactly("enum", "easy", "hard", "java");
        assertThat(q.options()).extracting(Option::option).containsExactly("yes", "no");
        assertThat(q.optSize()).isEqualTo(2);
        assertThat(q.isCorrectAnswer(List.of(option("yes", null, true)))).isTrue();
    }

    @Test
    void newQuestionWithoutTagsDoesNotFail() {
        NewQuestion empty = new NewQuestion(null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null);
        assertThat(empty.toQuestion(null).tags()).isEmpty();
    }

    @Test
    void questionForTestHidesAnswers() {
        Question q = question().withCorrectSelected().forTest();
        assertThat(q.options()).allSatisfy(o -> {
            assertThat(o.correct()).isNull();
            assertThat(o.selected()).isNull();
            assertThat(o.answer()).isNull();
        });
        assertThat(q.optSize()).isEqualTo(3);
    }

    @Test
    void questionForTestKeepsOnlyThePreviousSelection() {
        Question q = question().withCorrectSelected().forTest(List.of(option("a", null, true), option("b", null, false)));
        assertThat(q.options()).extracting(Option::selected).containsExactly(true, false, false);
        assertThat(q.options()).allSatisfy(o -> assertThat(o.correct()).isNull());
        assertThat(question().correctCount()).isEqualTo(2);
    }

    @Test
    void correctCountIsNotSentAsJson() {
        String json = tools.jackson.databind.json.JsonMapper.builder().build().writeValueAsString(question().forTest());
        assertThat(json).doesNotContain("correctCount").contains("\"optSize\":3");
    }

    @Test
    void questionJsonWithoutOptSizeLoads() {
        String json = """
                {"id":"x-001","exam":"x","tags":"one","options":[{"option":"a","correct":true},{"option":"b"}]}
                """;
        Question q = tools.jackson.databind.json.JsonMapper.builder().build().readValue(json, Question.class);
        assertThat(q.optSize()).isEqualTo(2);
        assertThat(q.tags()).containsExactly("one");
    }

    @Test
    void nextId() {
        assertThat(IdManager.getNext("1Z0-819", "1Z0-819-009")).isEqualTo("1Z0-819-010");
    }

}
