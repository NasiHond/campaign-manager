package com.fhict.campaignmanager.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends IllegalArgumentException implements ApiException {
    public ForbiddenException(String detail) {
        super(detail);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.FORBIDDEN;
    }

    @Override
    public String getType() {
        return "/problems/forbidden";
    }
}
