package com.learnview.dto;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.learnview.domain.Option;
import com.learnview.domain.Question;
import com.learnview.domain.Reference;

/** A question as the "Submit New Question" form sends it. */
@JsonInclude(Include.NON_NULL)
public record NewQuestion(
        String category,
        String subcategory,
        String exam,
        String tags,
        String text,
        String code,
        String option1text, String option1answer, String option1correct,
        String option2text, String option2answer, String option2correct,
        String option3text, String option3answer, String option3correct,
        String option4text, String option4answer, String option4correct,
        String option5text, String option5answer, String option5correct,
        String explanation,
        String sourceDescription,
        String sourceLink) {

    private static final String TRUE = "true";

    public Question toQuestion(String id) {

        // tags may be separated by spaces, commas or semicolons
        List<String> tagList = tags == null ? List.of()
                : Arrays.stream(tags.split("[\\s,;]+")).filter(t -> !t.isBlank()).distinct().toList();

        List<Option> options = new ArrayList<>();
        addOption(options, option1text, option1answer, option1correct);
        addOption(options, option2text, option2answer, option2correct);
        addOption(options, option3text, option3answer, option3correct);
        addOption(options, option4text, option4answer, option4correct);
        addOption(options, option5text, option5answer, option5correct);

        return new Question(id, category, subcategory, exam, text, code, List.copyOf(options), tagList, explanation, new Reference(sourceDescription, sourceLink));
    }

    private static void addOption(List<Option> options, String text, String answer, String correct) {
        // unused (blank) options are not part of the question
        if (text == null || text.isBlank())
            return;
        boolean isCorrect = TRUE.equalsIgnoreCase(correct);
        options.add(new Option(text, isCorrect, isCorrect, answer));
    }

}
