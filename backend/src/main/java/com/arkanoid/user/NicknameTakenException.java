package com.arkanoid.user;

import com.arkanoid.common.ApiException;
import org.springframework.http.HttpStatus;

public class NicknameTakenException extends ApiException {
    public NicknameTakenException() {
        super(HttpStatus.CONFLICT, "NICKNAME_TAKEN", "Nickname is already taken!");
    }
}
