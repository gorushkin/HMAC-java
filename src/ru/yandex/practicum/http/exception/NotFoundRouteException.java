package ru.yandex.practicum.http.exception;

public class NotFoundRouteException extends HttpException {
    public NotFoundRouteException(String route) {
        super(404, ErrorCode.invalid_route);
    }
}
