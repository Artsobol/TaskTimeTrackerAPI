package io.github.artsobol.tasktimetrackerapi.exception.security;

import io.github.artsobol.tasktimetrackerapi.exception.base.BaseException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class AuthenticationException extends BaseException {
    public AuthenticationException(String messageKey, Object... messageArgs) {
        super(messageKey, messageKey, HttpStatus.UNAUTHORIZED, Map.of(), null, messageArgs);
    }
}
