package com.ullaes.hadi.common.error;

import java.util.Map;

public class ConflictException extends AppException {

    public ConflictException(String message, Map<String, Object> details) {
        super(ErrorCode.CONFLICT, message, details);
    }

    public ConflictException(String message) {
        super(ErrorCode.CONFLICT, message);
    }
}
