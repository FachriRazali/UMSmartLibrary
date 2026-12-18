package com.um.smartlibrary.utils;

import java.util.regex.Pattern;

/**
 * Input validation helpers, including strict Universiti Malaya student domain enforcement.
 */
public final class ValidationUtils {

    public static final String UM_STUDENT_DOMAIN = "@siswa.um.edu.my";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@siswa\\.um\\.edu\\.my$",
            Pattern.CASE_INSENSITIVE
    );

    private ValidationUtils() {
    }

    public static boolean isValidUmStudentEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        return !trimmed.isEmpty() && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
