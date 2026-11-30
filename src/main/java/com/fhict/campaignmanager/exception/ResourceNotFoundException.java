package com.fhict.campaignmanager.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends IllegalArgumentException implements ApiException {
    public ResourceNotFoundException(String detail) {
        super(detail);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }

    @Override
    public String getType() {
        return "/problems/not-found";
    }
}
