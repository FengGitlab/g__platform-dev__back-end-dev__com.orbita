package com.orbita.activiti.core.exception;

/**
 * 不正确的task definition key
 */
public class NonCurrentTaskException extends Exception {

    public NonCurrentTaskException() {
    }

    public NonCurrentTaskException(String message) {
        super(message);
    }

}
