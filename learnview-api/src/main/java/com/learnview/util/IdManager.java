package com.learnview.util;

public final class IdManager {

    private IdManager() {
    }

    /** Next id for an exam, e.g. "1Z0-819-009" becomes "1Z0-819-010". */
    public static String getNext(String exam, String lastId) {
        int intId = Integer.parseInt(lastId.substring(exam.length() + 1));
        return "%s-%03d".formatted(exam, intId + 1);
    }

}
