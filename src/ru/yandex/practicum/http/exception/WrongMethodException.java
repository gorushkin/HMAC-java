package ru.yandex.practicum.http.exception;

public class WrongMethodException extends RuntimeException {
    public WrongMethodException(String method) {
        super(String.format("Wrong method: %s", method));
    }
}
