package com.onlinejudge.exception;

public class ProblemNotFoundException extends RuntimeException {

    public ProblemNotFoundException() {
        super("Problem not found");
    }

    public ProblemNotFoundException(String message) {
        super(message);
    }
}
