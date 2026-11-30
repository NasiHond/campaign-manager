package com.fhict.campaignmanager.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends IllegalArgumentException implements ApiException {
    public BadRequestException(String detail) {
        super(detail);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }

    @Override
    public String getType() {
        return "/problems/bad-request";
    }
}
