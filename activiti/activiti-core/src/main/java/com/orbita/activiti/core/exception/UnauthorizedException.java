package com.orbita.activiti.core.exception;

/**
 * 不正确的assignee
 */
public class UnauthorizedException extends Exception {

    public UnauthorizedException() {
    }

    public UnauthorizedException(String message) {
        super(message);
    }

}
