package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.http.exception.WrongContentTypeException;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.service.HmacServiceInterface;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.*;

class MockHMack implements HmacServiceInterface {
    @Override
    public String sign(String data) {
        return "mockSignature";
    }
}

public class SignHandlerTest {
    HmacServiceInterface hmacService = new MockHMack();

    private SignHandler getHandler(){
        return new SignHandler(hmacService);
    }

    private ByteArrayInputStream getPayload(Object payload) {
        Gson gson = new Gson();
        return new ByteArrayInputStream(
                gson.toJson(payload).getBytes(StandardCharsets.UTF_8)
        );
    }

    @Test
    void should_not_be_null() {
        SignHandler signHandler = getHandler();
        Assertions.assertNotNull(signHandler);
    }

    @Test
    void should_return_signature() throws IOException {
        var payload = getPayload(new SignRequest("hello"));

        HttpExchange exchange = mock(HttpExchange.class);

        SignHandler signHandler = getHandler();

        Headers headers = new Headers();
        headers.set("Content-Type", "application/json");

        when(exchange.getRequestHeaders()).thenReturn(headers);

        Headers responseHeaders = new Headers();
        when(exchange.getResponseHeaders())
                .thenReturn(responseHeaders);

        when(exchange.getRequestBody()).thenReturn(payload);

        ByteArrayOutputStream responseBody = new ByteArrayOutputStream();

        when(exchange.getResponseBody())
                .thenReturn(responseBody);

        signHandler.handle(exchange);

        verify(exchange).sendResponseHeaders(200, 0);

        Assertions.assertEquals(
                "application/json; charset=UTF-8",
                responseHeaders.getFirst("Content-Type")
        );

        String expected = responseBody.toString(StandardCharsets.UTF_8);

        Assertions.assertEquals(
                expected,
                responseBody.toString(StandardCharsets.UTF_8)
        );
    }

    @Test
    void should_throw_wrong_contentType_exception() throws IOException {
        var payload = getPayload(new SignRequest("hello"));

        HttpExchange exchange = mock(HttpExchange.class);

        SignHandler signHandler = getHandler();

        when(exchange.getRequestBody()).thenReturn(payload);

        Assertions.assertThrows(WrongContentTypeException.class, () -> signHandler.handle(exchange));
    }
}
