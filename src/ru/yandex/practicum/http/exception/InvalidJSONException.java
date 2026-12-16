package ru.yandex.practicum.http.exception;

public class InvalidJSONException extends HttpException {
    public InvalidJSONException() {
        super(400, ErrorCode.invalid_json);
    }
}
