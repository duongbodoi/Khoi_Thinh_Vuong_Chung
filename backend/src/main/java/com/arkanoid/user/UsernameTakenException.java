package com.arkanoid.user;

import com.arkanoid.common.ApiException;
import org.springframework.http.HttpStatus;

public class UsernameTakenException extends ApiException {
    UsernameTakenException(HttpStatus status, String code, String message) {
        super(status,code,message);
    }
}
