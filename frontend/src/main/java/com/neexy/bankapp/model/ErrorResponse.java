package com.neexy.bankapp.model;

import java.util.Map;

public record ErrorResponse(
        boolean success,
        int status,
        String error,
        String message,
        String path,
        String timestamp,
        Map<String, String> validationErrors
) {
}
