package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.yandex.practicum.http.exception.InvalidBodyLengthException;
import ru.yandex.practicum.http.exception.InvalidContentTypeException;
import ru.yandex.practicum.http.exception.InvalidJSONException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

abstract class BaseHttpHandler implements HttpHandler {
   final int maxMsgSizeBytes;

    public BaseHttpHandler(int maxMsgSizeBytes) {
        this.maxMsgSizeBytes = maxMsgSizeBytes;
    }

    void validatePayloadSize(String  msg) {
        int sizeBytes = msg.getBytes(StandardCharsets.UTF_8).length;

        if (sizeBytes > maxMsgSizeBytes) {
            throw new InvalidBodyLengthException();
        }
    }

    void validateContentType(HttpExchange httpExchange) {

        if (httpExchange.getRequestHeaders() == null || httpExchange.getRequestHeaders().isEmpty()) {
            throw new InvalidContentTypeException();
        }

        String contentType = httpExchange.getRequestHeaders().getFirst("Content-Type");

        if (!contentType.equals("application/json")) {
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
            return gson.fromJson(messageSerialized, clazz);
        } catch (RuntimeException e) {
            throw new InvalidJSONException();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
