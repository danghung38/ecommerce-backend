package com.danghung.ecommerce.utils;

import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;

public final class VersionUtil {
    private VersionUtil() {}

    public static void checkVersion(Long expected, Long actual) {
        if (expected == null || !expected.equals(actual)) {
            throw new AppException(ErrorCode.VERSION_CONFLICT);
        }
    }
}
