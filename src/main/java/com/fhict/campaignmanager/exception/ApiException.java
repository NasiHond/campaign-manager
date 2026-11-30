package com.fhict.campaignmanager.exception;

import org.springframework.http.HttpStatus;

public interface ApiException {
    HttpStatus getStatus();

    String getType();
}
