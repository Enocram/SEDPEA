package com.academicpipeline.platform.utils;

public final class TextUtils {

    private TextUtils() {
    }

    public static int countWords(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }
}
