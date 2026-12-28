package com.arkanoid.user;

public class NicknameTakenException extends RuntimeException {
    public NicknameTakenException(String message) {
        super(message);
    }
}
