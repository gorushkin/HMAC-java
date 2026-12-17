package ru.yandex.practicum.model;

import ru.yandex.practicum.http.exception.ErrorCode;

public record ErrorResponse(ErrorCode errorCode) {
}
