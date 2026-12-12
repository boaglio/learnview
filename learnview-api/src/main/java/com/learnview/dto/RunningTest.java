package com.learnview.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.learnview.domain.Question;
import com.learnview.domain.Test;

@JsonInclude(Include.NON_NULL)
public record RunningTest(String msg, Question question, Test test, Integer position, Integer choose) {

    /** A question to answer: its position in the test and how many options are correct. */
    public static RunningTest at(Question question, Test test, int position, int choose) {
        return new RunningTest(null, question, test, position, choose);
    }

    /** No question to answer: the test is completed. */
    public static RunningTest done(Test test) {
        return new RunningTest(null, null, test, null, null);
    }

    public static RunningTest error(String msg) {
        return new RunningTest(msg, null, null, null, null);
    }

}
