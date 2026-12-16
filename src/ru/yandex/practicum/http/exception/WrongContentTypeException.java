package ru.yandex.practicum.http.exception;

public class WrongContentTypeException extends RuntimeException {
    public WrongContentTypeException(String contentType) {
        super("Wrong content type: " + contentType);
    }

    public WrongContentTypeException() {
        super("Wrong content type");
    }
}
