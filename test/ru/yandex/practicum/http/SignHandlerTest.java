package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.http.exception.InvalidBodyLengthException;
import ru.yandex.practicum.http.exception.InvalidContentTypeException;
import ru.yandex.practicum.http.exception.InvalidJSONException;
import ru.yandex.practicum.http.exception.InvalidObjectException;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.SignResponse;
import ru.yandex.practicum.service.HmacServiceInterface;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.Mockito.*;

public class SignHandlerTest {
    HmacServiceInterface mockHMac = mock(HmacServiceInterface.class);

    private SignHandler getHandler() {
        return new SignHandler(15, mockHMac);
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
        String msg = "hello";
        String expectedSignature = "test-signature";

        var payload = getPayload(new SignRequest(msg));

        HttpExchange exchange = mock(HttpExchange.class);
        SignHandler signHandler = getHandler();

        Headers headers = new Headers();
        headers.set("Content-Type", "application/json");

        when(mockHMac.sign(msg)).thenReturn(expectedSignature);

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

        String actualBody = responseBody.toString(StandardCharsets.UTF_8);

        SignResponse actual = new Gson()
                .fromJson(actualBody, SignResponse.class);

        Assertions.assertNotNull(actual);
        Assertions.assertEquals(expectedSignature, actual.signature());

        verify(mockHMac).sign(msg);
    }

    @Test
    void should_throw_wrong_contentType_exception() {
        var payload = getPayload(new SignRequest("hello"));

        HttpExchange exchange = mock(HttpExchange.class);

        SignHandler signHandler = getHandler();

        when(exchange.getRequestBody()).thenReturn(payload);

        Assertions.assertThrows(InvalidContentTypeException.class, () -> signHandler.handle(exchange));
    }

    @Test
    void should_throw_invalid_json_exception() {
        var payload = getPayload("hello");

        HttpExchange exchange = mock(HttpExchange.class);
        SignHandler signHandler = getHandler();

        Headers headers = new Headers();
        headers.set("Content-Type", "application/json");

        when(exchange.getRequestHeaders()).thenReturn(headers);

        when(exchange.getRequestBody()).thenReturn(payload);

        ByteArrayOutputStream responseBody = new ByteArrayOutputStream();

        when(exchange.getResponseBody())
                .thenReturn(responseBody);

        Assertions.assertThrows(InvalidJSONException.class, () -> signHandler.handle(exchange));
    }

    private void makeThrowableTest(ByteArrayInputStream payload, Class<? extends Throwable> clazz) {
        HttpExchange exchange = mock(HttpExchange.class);
        SignHandler signHandler = getHandler();

        Headers headers = new Headers();

        headers.set("Content-Type", "application/json");

        when(exchange.getRequestHeaders()).thenReturn(headers);

        when(exchange.getRequestBody()).thenReturn(payload);

        ByteArrayOutputStream responseBody = new ByteArrayOutputStream();

        when(exchange.getResponseBody())
                .thenReturn(responseBody);

        Assertions.assertThrows(clazz, () -> signHandler.handle(exchange));
    }

    @Test
    void should_throw_invalid_msg_exception() {
        record WrongMessage1(String message) {
        }
        record WrongMessage2(int message) {
        }

        var payload1 = getPayload(new WrongMessage1("hello"));
        var payload2 = getPayload(new SignRequest(""));
        var payload3 = getPayload(new WrongMessage2(15));
        var payload4 = getPayload(new SignRequest(null));

        List<ByteArrayInputStream> payloads = List.of(payload1,  payload2, payload3, payload4);

        for (ByteArrayInputStream payload : payloads) {
            makeThrowableTest(payload, InvalidObjectException.class);
        }
    }

    @Test
    void should_throw_invalid_body_length_exception() {
        var payload = getPayload(new SignRequest("hello".repeat(500)));

        makeThrowableTest(payload, InvalidBodyLengthException.class);
    }
}
