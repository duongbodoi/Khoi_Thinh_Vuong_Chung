package com.arkanoid.user;

import com.arkanoid.common.ApiException;
import org.springframework.http.HttpStatus;

public class NicknameTakenException extends ApiException {
    public NicknameTakenException(HttpStatus status, String code, String message) {
        super(status,code,message);
    }
}
