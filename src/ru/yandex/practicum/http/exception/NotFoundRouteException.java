package ru.yandex.practicum.http.exception;

public class NotFoundRouteException extends HttpException {
    public NotFoundRouteException(String route) {
        super(String.format("Route not found: %s", route));
    }
}
