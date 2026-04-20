package com.ullaes.hadi.common.error;

import java.util.Map;

public class BusinessRuleViolationException extends AppException {

    public BusinessRuleViolationException(String message, Map<String, Object> details) {
        super(ErrorCode.BUSINESS_RULE_VIOLATION, message, details);
    }

    public BusinessRuleViolationException(String message) {
        super(ErrorCode.BUSINESS_RULE_VIOLATION, message);
    }
}
