package ru.yandex.practicum.http.exception;

public class HttpException extends RuntimeException {
    public HttpException(String message) {
        super(message);
    }
}
