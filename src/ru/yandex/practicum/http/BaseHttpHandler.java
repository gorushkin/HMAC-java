package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.yandex.practicum.http.exception.InvalidContentTypeException;
import ru.yandex.practicum.http.exception.InvalidMessageLengthException;
import ru.yandex.practicum.http.exception.InvalidPayloadException;
import ru.yandex.practicum.http.exception.HttpException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

abstract class BaseHttpHandler implements HttpHandler {
    private static final Gson REQUEST_GSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();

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

    private byte[] readBody(HttpExchange exchange, int maxBodyBytes) throws IOException {
        try (InputStream input = exchange.getRequestBody()) {
            byte[] body = input.readNBytes(maxBodyBytes + 1);
            if (body.length > maxBodyBytes) {
                throw new InvalidMessageLengthException();
            }
            return body;
        }
    }

    protected JsonObject parseRequestBody(HttpExchange httpExchange, int maxBodyBytes) {
        try {
            String body = new String(readBody(httpExchange, maxBodyBytes), StandardCharsets.UTF_8);
            JsonObject result = REQUEST_GSON.fromJson(body, JsonObject.class);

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
