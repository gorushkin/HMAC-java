package ru.yandex.practicum.http.exception;

public class HttpException extends RuntimeException {
    private final int responseCode;
    private final ErrorCode errorCode;

    public HttpException(int responseCode, ErrorCode errorCode) {
        super(errorCode.name());
        this.responseCode = responseCode;
        this.errorCode = errorCode;
    }

    public int getResponseCode() {
        return responseCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}