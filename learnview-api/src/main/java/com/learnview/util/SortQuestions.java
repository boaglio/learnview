package com.learnview.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

public final class SortQuestions {

    private SortQuestions() {
    }

    /** The numbers 1..listSize in random order. */
    public static List<Integer> getRandomQuestions(int listSize) {
        List<Integer> numbers = new ArrayList<>(IntStream.rangeClosed(1, listSize).boxed().toList());
        Collections.shuffle(numbers);
        return numbers;
    }
}
