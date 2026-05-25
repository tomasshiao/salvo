package com.codeoftheweb.salvo.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends AbstractApiException {
    public NotFoundException(String code, String message) {
        super(HttpStatus.NOT_FOUND, code, message);
    }
}
