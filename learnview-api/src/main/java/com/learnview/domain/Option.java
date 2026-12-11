package com.learnview.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public record Option(String option, Boolean selected, Boolean correct, String answer) {

    /** Same option with only its text, as shown to someone taking a test. */
    public Option withoutAnswer() {
        return new Option(option, null, null, null);
    }

    /** Same option, marked selected when it is a correct one. */
    public Option withCorrectSelected() {
        return new Option(option, Boolean.TRUE.equals(correct), correct, answer);
    }

}
