package com.onlinejudge.exception;

public class OAuthLoginRequiredException extends RuntimeException{
    public OAuthLoginRequiredException() {
        super("Use OAuth login for this account");
    }
}
