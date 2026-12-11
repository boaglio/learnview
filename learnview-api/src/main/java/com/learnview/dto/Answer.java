package com.learnview.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.learnview.domain.Option;

@JsonInclude(Include.NON_NULL)
public record Answer(String testID, String questionID, List<Option> options, Integer position, Boolean correct) {

    /** The answer as stored inside its test: no test id, not graded yet. */
    public Answer toStored() {
        return new Answer(null, questionID, options, position, null);
    }

    public Answer withCorrect(boolean isCorrect) {
        return new Answer(testID, questionID, options, position, isCorrect);
    }

}
