package com.linkjobs.exception;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiErrorResponse {
    private int status;
    private String error;
    private String message;
}
