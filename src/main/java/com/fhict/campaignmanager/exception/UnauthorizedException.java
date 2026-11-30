package com.fhict.campaignmanager.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends IllegalStateException {
    private static final HttpStatus status = HttpStatus.UNAUTHORIZED;
    private static final String TYPE = "/problems/unauthorized";
    public UnauthorizedException(String detail) {
        super(detail);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getType() {
        return TYPE;
    }
}
