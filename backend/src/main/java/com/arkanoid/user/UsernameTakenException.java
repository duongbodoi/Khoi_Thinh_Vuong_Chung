package com.arkanoid.user;

public class UsernameTakenException extends RuntimeException {
    UsernameTakenException(String message) {
        super(message);
    }
}
