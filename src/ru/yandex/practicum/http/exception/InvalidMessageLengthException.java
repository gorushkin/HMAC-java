package ru.yandex.practicum.http.exception;

public class InvalidMessageLengthException extends HttpException {
    public InvalidMessageLengthException() {
        super(413, ErrorCode.invalid_body_length);
    }
}
