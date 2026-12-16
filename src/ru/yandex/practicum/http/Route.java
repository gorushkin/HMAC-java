package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpHandler;

import java.util.regex.Pattern;

record Route(
        String method,
        Pattern path,
        HttpHandler handler
) {
}
