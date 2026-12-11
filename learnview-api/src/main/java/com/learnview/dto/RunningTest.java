package com.learnview.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.learnview.domain.Question;
import com.learnview.domain.Test;

@JsonInclude(Include.NON_NULL)
public record RunningTest(String msg, Question question, Test test) {

    public static RunningTest error(String msg) {
        return new RunningTest(msg, null, null);
    }

}
