package com.learnview.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.learnview.domain.Question;

@JsonInclude(Include.NON_NULL)
public record TestResults(
        String msg,
        String testID,
        String username,
        String exam,
        LocalDateTime when,
        Integer correct,
        Integer total,
        Integer position,
        Question question,
        Answer answer) {

    public static TestResults error(String msg) {
        return new TestResults(msg, null, null, null, null, null, null, null, null, null);
    }

}
