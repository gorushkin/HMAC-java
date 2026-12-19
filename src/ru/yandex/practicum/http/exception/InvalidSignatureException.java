package ru.yandex.practicum.http.exception;

public class InvalidSignatureException extends HttpException {
    public InvalidSignatureException() {
        super(400, ErrorCode.invalid_signature_format);
    }
}
