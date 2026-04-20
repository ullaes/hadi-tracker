package com.ullaes.hadi.common.error;

import java.util.Map;

public class InvalidStateTransitionException extends AppException {

    public InvalidStateTransitionException(String message, Map<String, Object> details) {
        super(ErrorCode.INVALID_STATE_TRANSITION, message, details);
    }

    public InvalidStateTransitionException(String message) {
        super(ErrorCode.INVALID_STATE_TRANSITION, message);
    }
}
