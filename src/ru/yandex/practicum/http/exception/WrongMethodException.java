package ru.yandex.practicum.http.exception;

public class WrongMethodException extends HttpException {
    public WrongMethodException() {
        super(405, ErrorCode.invalid_method);
    }
}
