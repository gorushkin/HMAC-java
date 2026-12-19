package ru.yandex.practicum.http.exception;

public class InvalidContentTypeException extends HttpException {
    public InvalidContentTypeException() {
        super(415, ErrorCode.invalid_content_type);
    }
}
