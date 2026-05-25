package com.codeoftheweb.salvo.exception;

import com.codeoftheweb.salvo.utils.Labels;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.lang.NonNull;

import java.time.Instant;
import java.util.Map;

@RestController
public class ApiErrorController implements ErrorController {
    private final ErrorAttributes errorAttributes;

    public ApiErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @RequestMapping("/error")
    public ResponseEntity<ApiErrorResponse> handleError(@NonNull HttpServletRequest request) {
        Map<String, Object> attributes = errorAttributes.getErrorAttributes(
            new ServletWebRequest(request),
            ErrorAttributeOptions.of(ErrorAttributeOptions.Include.MESSAGE)
        );

        HttpStatus status = resolveStatus(request, attributes);
        String message = resolveMessage(status, attributes);
        String code = resolveCode(status);

        ApiErrorResponse body = new ApiErrorResponse(
            Instant.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI(),
            code
        );

        return ResponseEntity.status(status).body(body);
    }

    private static HttpStatus resolveStatus(HttpServletRequest request, Map<String, Object> attributes) {
        Object statusAttribute = attributes.get(RequestDispatcher.ERROR_STATUS_CODE);
        if (statusAttribute instanceof Integer statusCode) {
            HttpStatus status = HttpStatus.resolve(statusCode);
            if (status != null) {
                return status;
            }
        }

        Object requestStatus = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (requestStatus instanceof Integer statusCode) {
            HttpStatus status = HttpStatus.resolve(statusCode);
            if (status != null) {
                return status;
            }
        }

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private static String resolveMessage(HttpStatus status, Map<String, Object> attributes) {
        Object message = attributes.get("message");
        if (message instanceof String messageText && !messageText.isBlank()) {
            return messageText;
        }

        return switch (status) {
            case NOT_FOUND -> Labels.NOT_FOUND_MSG;
            case BAD_REQUEST -> Labels.MALFORMED_REQUEST_MSG;
            case UNAUTHORIZED -> Labels.UNAUTHORIZED_MSG;
            case FORBIDDEN -> Labels.ACCESS_DENIED_MSG;
            case CONFLICT -> Labels.CONFLICT_MSG;
            default -> Labels.INTERNAL_ERROR_MSG;
        };
    }

    private static String resolveCode(HttpStatus status) {
        return switch (status) {
            case NOT_FOUND -> Labels.NOT_FOUND_CODE;
            case BAD_REQUEST -> Labels.MALFORMED_REQUEST_CODE;
            case UNAUTHORIZED -> Labels.UNAUTHORIZED_CODE;
            case FORBIDDEN -> Labels.ACCESS_DENIED_CODE;
            case CONFLICT -> Labels.CONFLICT_CODE;
            default -> Labels.INTERNAL_ERROR_CODE;
        };
    }
}
