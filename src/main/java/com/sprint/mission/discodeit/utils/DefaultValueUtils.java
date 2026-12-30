package com.sprint.mission.discodeit.utils;

public final class DefaultValueUtils {

    private DefaultValueUtils() {
    }

    public static String defaultIfEmpty(String value, String defaultValue) {
        return value == null || value.isEmpty() ? defaultValue : value;
    }

    public static String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
