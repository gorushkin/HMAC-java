package ru.yandex.practicum.http.exception;

public class InvalidBodyLengthException extends HttpException {
    public InvalidBodyLengthException() {
        super(400, ErrorCode.invalid_body_length);
    }
}
