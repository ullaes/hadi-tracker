package com.ullaes.hadi.common.error;

import java.util.Map;

public class NotFoundException extends AppException {

    public NotFoundException(String message, Map<String, Object> details) {
        super(ErrorCode.NOT_FOUND, message, details);
    }

    public NotFoundException(String message) {
        super(ErrorCode.NOT_FOUND, message);
    }
}
