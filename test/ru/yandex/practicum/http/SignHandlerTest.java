package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.http.exception.InvalidMessageLengthException;
import ru.yandex.practicum.http.exception.InvalidContentTypeException;
import ru.yandex.practicum.http.exception.InvalidPayloadException;
import ru.yandex.practicum.http.exception.InvalidMessageException;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.SignResponse;
import ru.yandex.practicum.service.HmacService;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import static org.mockito.Mockito.*;

public class SignHandlerTest {
    HmacService mockHMac = mock(HmacService.class);
    PayloadValidator validator = mock(PayloadValidator.class);

    private SignHandler getHandler() {
        when(validator.maxBodySizeBytes()).thenReturn(1024);
        return new SignHandler(mockHMac, validator);
    }

    private ByteArrayInputStream getPayload(Object payload) {
        Gson gson = new Gson();
        return new ByteArrayInputStream(
                gson.toJson(payload).getBytes(StandardCharsets.UTF_8)
        );
    }

    private void prepareTestData(Object request, HttpExchange exchange) {
        var payload = getPayload(request);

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
    }

    @Test
    void should_not_be_null() {
        SignHandler signHandler = getHandler();
        Assertions.assertNotNull(signHandler);
    }

    @Test
    void should_return_signature() throws IOException, NoSuchAlgorithmException, InvalidKeyException {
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
        verify(validator).validate(new SignRequest(msg));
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
    void should_throw_invalid_json_exception_when_payload_is_not_valid_json() {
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

        Assertions.assertThrows(InvalidPayloadException.class, () -> signHandler.handle(exchange));
    }

    @Test
    void should_throw_invalid_msg_exception() throws IOException {
        SignRequest request = new SignRequest("hello");
        HttpExchange exchange = mock(HttpExchange.class);

        prepareTestData(request, exchange);

        SignHandler signHandler = getHandler();

        doThrow(InvalidMessageException.class)
                .when(validator)
                .validate(request);

        Assertions.assertThrows(
                InvalidMessageException.class,
                () -> signHandler.handle(exchange)
        );
    }

    @Test
    void should_throw_invalid_body_length_exception() {
        SignRequest request = new SignRequest("hello");
        HttpExchange exchange = mock(HttpExchange.class);

        prepareTestData(request, exchange);

        SignHandler signHandler = getHandler();

        doThrow(InvalidMessageLengthException.class)
                .when(validator)
                .validate(request);

        Assertions.assertThrows(
                InvalidMessageLengthException.class,
                () -> signHandler.handle(exchange)
        );
    }

    @Test
    void should_throw_invalid_json_exception_when_payload_is_null() {
        SignRequest request = null;
        HttpExchange exchange = mock(HttpExchange.class);

        prepareTestData(request, exchange);

        SignHandler signHandler = getHandler();

        Assertions.assertThrows(
                InvalidPayloadException.class,
                () -> signHandler.handle(exchange)
        );
    }
}
