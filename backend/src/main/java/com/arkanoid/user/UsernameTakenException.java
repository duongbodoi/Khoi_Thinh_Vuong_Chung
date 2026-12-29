package com.arkanoid.user;

import com.arkanoid.common.ApiException;
import org.springframework.http.HttpStatus;

public class UsernameTakenException extends ApiException {
    public UsernameTakenException() {
        super(HttpStatus.CONFLICT, "USERNAME_TAKEN", "Username is already taken!");
    }
}
