package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.yandex.practicum.http.exception.InvalidContentTypeException;
import ru.yandex.practicum.http.exception.InvalidPayloadException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

abstract class BaseHttpHandler implements HttpHandler {
    void validateContentType(HttpExchange httpExchange) {
        if (httpExchange.getRequestHeaders() == null || httpExchange.getRequestHeaders().isEmpty()) {
            throw new InvalidContentTypeException();
        }

        String contentType = httpExchange.getRequestHeaders().getFirst("Content-Type");

        if (contentType == null || !contentType.equals("application/json")) {
            throw new InvalidContentTypeException();
        }
    }

    public void sendResponseWithBody(Object data, HttpExchange exchange, int rCode) throws IOException {
        Gson gson = new Gson();
        String json = gson.toJson(data);
        byte[] response = json.getBytes(StandardCharsets.UTF_8);

        Headers headers = exchange.getResponseHeaders();

        headers.set("Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(rCode, 0);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }

    protected <T> T parseRequestBody(HttpExchange httpExchange, Class<T> clazz) {
        try {
            InputStream inputStream = httpExchange.getRequestBody();
            String messageSerialized = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

            Gson gson = new Gson();
            T result = gson.fromJson(messageSerialized, clazz);

            if (result == null) {
                throw new InvalidPayloadException();
            }

            return result;
        } catch (RuntimeException e) {
            throw new InvalidPayloadException();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
