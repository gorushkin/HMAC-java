package ru.yandex.practicum.http.exception;

public class WrongMethodException extends HttpException {
    public WrongMethodException() {
        super(403, ErrorCode.invalid_method);
    }
}
