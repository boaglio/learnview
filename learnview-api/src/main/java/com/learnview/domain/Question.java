package com.learnview.domain;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
@Document("questions")
public record Question(
        @Id String id,
        String category,
        String subcategory,
        String exam,
        String text,
        String code,
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY) List<Option> options,
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY) List<String> tags,
        String explanation,
        Reference source) {

    /**
     * The question as shown to someone taking a test: no tags, explanation,
     * source or any hint of which options are correct.
     */
    public Question forTest() {
        List<Option> plainOptions = options == null ? List.of() : options.stream().map(Option::withoutAnswer).toList();
        return new Question(id, category, subcategory, exam, text, code, plainOptions, null, null, null);
    }

    /**
     * The question as shown to someone taking a test, with the options they
     * already selected (matched by text) marked.
     */
    public Question forTest(List<Option> userOptions) {
        Set<String> selected = userOptions == null ? Set.of()
                : userOptions.stream().filter(o -> Boolean.TRUE.equals(o.selected())).map(Option::option)
                        .collect(Collectors.toSet());
        List<Option> plainOptions = options == null ? List.of()
                : options.stream().map(o -> new Option(o.option(), selected.contains(o.option()), null, null)).toList();
        return new Question(id, category, subcategory, exam, text, code, plainOptions, null, null, null);
    }

    /** Number of correct options, so the test page knows whether to offer one choice or several. */
    public int correctCount() {
        return options == null ? 0 : (int) options.stream().filter(o -> Boolean.TRUE.equals(o.correct())).count();
    }

    /** The same question with every correct option marked as selected. */
    public Question withCorrectSelected() {
        List<Option> marked = options == null ? List.of() : options.stream().map(Option::withCorrectSelected).toList();
        return new Question(id, category, subcategory, exam, text, code, marked, tags, explanation, source);
    }

    /** Number of options, sent to the front end; derived, so never stored or read. */
    @JsonProperty("optSize")
    public int optSize() {
        return options == null ? 0 : options.size();
    }

    /**
     * An answer is correct when every option the user selected is a correct one
     * and every correct option was selected. Options are matched by their text,
     * so the order the client sends them in does not matter.
     */
    public boolean isCorrectAnswer(List<Option> userOptions) {
        if (options == null || userOptions == null)
            return false;
        Set<String> selectedByUser = userOptions.stream().filter(o -> Boolean.TRUE.equals(o.selected()))
                .map(Option::option).collect(Collectors.toSet());
        Set<String> correctOptions = options.stream().filter(o -> Boolean.TRUE.equals(o.correct()))
                .map(Option::option).collect(Collectors.toSet());
        return selectedByUser.equals(correctOptions);
    }

}
