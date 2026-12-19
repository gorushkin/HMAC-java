package ru.yandex.practicum.http.exception;

public class InvalidPayloadException extends HttpException {
    public InvalidPayloadException() {
        super(400, ErrorCode.invalid_json);
    }
}
