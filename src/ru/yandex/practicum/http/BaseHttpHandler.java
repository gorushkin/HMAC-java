package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.yandex.practicum.http.exception.InvalidContentTypeException;
import ru.yandex.practicum.http.exception.InvalidPayloadException;
import ru.yandex.practicum.http.exception.HttpException;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

abstract class BaseHttpHandler implements HttpHandler {
    void validateContentType(HttpExchange httpExchange) {
        if (httpExchange.getRequestHeaders() == null || httpExchange.getRequestHeaders().isEmpty()) {
            throw new InvalidContentTypeException();
        }

        String contentType = httpExchange.getRequestHeaders().getFirst("Content-Type");

        if (contentType == null || !contentType.matches("(?i)application/json(?:\\s*;\\s*charset\\s*=\\s*utf-8)?")) {
            throw new InvalidContentTypeException();
        }
    }

    public void sendResponseWithBody(Object data, HttpExchange exchange, int rCode) throws IOException {
        String json = new Gson().toJson(data);
        byte[] response = json.getBytes(StandardCharsets.UTF_8);

        Headers headers = exchange.getResponseHeaders();

        headers.set("Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(rCode, 0);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }

    protected JsonObject parseRequestBody(HttpExchange httpExchange) {
        try {
            String body = new String(httpExchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JsonObject result = new Gson().fromJson(body, JsonObject.class);

            if (result == null) {
                throw new InvalidPayloadException();
            }
            return result;
        } catch (HttpException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new InvalidPayloadException();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected String requireString(JsonObject body, String field, HttpException error) {
        var value = body.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw error;
        }
        return value.getAsString();
    }

}
