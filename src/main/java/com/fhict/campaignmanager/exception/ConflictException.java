package com.fhict.campaignmanager.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends IllegalArgumentException implements ApiException {
    public ConflictException(String detail) {
        super(detail);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }

    @Override
    public String getType() {
        return "/problems/conflict";
    }
}
