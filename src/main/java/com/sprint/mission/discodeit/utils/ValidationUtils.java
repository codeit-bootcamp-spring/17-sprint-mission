package com.sprint.mission.discodeit.utils;

import java.util.Collection;
import java.util.Objects;


public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static <T> T requireNonNull(T obj, String name) {
        return Objects.requireNonNull(obj, "[" + name + "] null은 허용되지 않습니다.");
    }

    public static <T extends Collection<?>> T requireNonEmpty(
            T value, String name
    ) {
        if (requireNonNull(value, name).isEmpty())
            throw new IllegalArgumentException(
                    "[" + name + "] 빈 컬렉션은 허용되지 않습니다."
            );

        return value;
    }

    public static byte[] requireNonEmpty(byte[] value, String name) {
        if (requireNonNull(value, name).length == 0)
            throw new IllegalArgumentException(
                    "[" + name + "] 빈 배열은 허용되지 않습니다."
            );

        return value;
    }

    public static String requireNonEmpty(String value, String name) {
        if (requireNonNull(value, name).isEmpty())
            throw new IllegalArgumentException(
                    "[" + name + "] 빈 문자열은 허용되지 않습니다."
            );

        return value;
    }

    // 문자열 검증
    public static String requireNonBlank(String value, String name) {
        if (requireNonNull(value, name).isBlank())
            throw new IllegalArgumentException(
                    "[" + name + "] 빈 문자열 또는 공백만으로 구성된 문자열은 허용되지 않습니다."
            );
        return value;
    }

}
