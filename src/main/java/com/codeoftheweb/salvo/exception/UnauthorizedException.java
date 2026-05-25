package com.codeoftheweb.salvo.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends AbstractApiException {
    public UnauthorizedException(String code, String message) {
        super(HttpStatus.UNAUTHORIZED, code, message);
    }
}
