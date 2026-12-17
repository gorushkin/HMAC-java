package ru.yandex.practicum.http.exception;

public class InvalidMessageException extends HttpException {
    public InvalidMessageException() {
        super(400, ErrorCode.invalid_msg);
    }
}
