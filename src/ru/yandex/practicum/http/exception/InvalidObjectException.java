package ru.yandex.practicum.http.exception;

public class InvalidObjectException extends HttpException {
    public InvalidObjectException(ErrorCode errorCode) {
        super(400, errorCode);
    }
}
