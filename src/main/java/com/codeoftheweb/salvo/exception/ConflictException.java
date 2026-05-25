package com.codeoftheweb.salvo.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends AbstractApiException {
    public ConflictException(String code, String message) {
        super(HttpStatus.CONFLICT, code, message);
    }
}
