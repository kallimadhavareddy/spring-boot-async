package com.kalli.tek.async.exception;

public class DownstreamHttpException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public DownstreamHttpException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int statusCode() {
        return statusCode;
    }

    public String responseBody() {
        return responseBody;
    }
}

