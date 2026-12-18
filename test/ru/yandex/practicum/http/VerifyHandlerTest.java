package ru.yandex.practicum.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.http.exception.*;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.VerifyRequest;
import ru.yandex.practicum.model.VerifyResponse;
import ru.yandex.practicum.codec.HmacService;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import static org.mockito.Mockito.*;

public class VerifyHandlerTest {
    HmacService mockHMac = mock(HmacService.class);
    PayloadValidator validator = mock(PayloadValidator.class);

    private VerifyHandler getHandler() {
        when(validator.maxBodySizeBytes()).thenReturn(1024);
        return new VerifyHandler(mockHMac, validator);
    }

    private ByteArrayInputStream getPayload(Object payload) {
        Gson gson = new Gson();
        return new ByteArrayInputStream(
                gson.toJson(payload).getBytes(StandardCharsets.UTF_8)
        );
    }

    @Test
    void should_not_be_null() {
        VerifyHandler verifyHandler = getHandler();
        Assertions.assertNotNull(verifyHandler);
    }

    @Test
    void should_verify_signature() throws IOException, NoSuchAlgorithmException, InvalidKeyException {
        String msg = "msg";
        String signature = "signature";
        Boolean expectedVerifyResult = true;

        var payload = getPayload(new VerifyRequest(msg, signature));

        HttpExchange exchange = mock(HttpExchange.class);
        VerifyHandler verifyHandler = getHandler();

        Headers headers = new Headers();
        headers.set("Content-Type", "application/json");

        when(mockHMac.verify(msg, signature)).thenReturn(expectedVerifyResult);

        when(exchange.getRequestHeaders()).thenReturn(headers);

        Headers responseHeaders = new Headers();

        when(exchange.getResponseHeaders())
                .thenReturn(responseHeaders);

        when(exchange.getRequestBody()).thenReturn(payload);

        ByteArrayOutputStream responseBody = new ByteArrayOutputStream();

        when(exchange.getResponseBody())
                .thenReturn(responseBody);

        verifyHandler.handle(exchange);

        verify(exchange).sendResponseHeaders(200, 0);

        Assertions.assertEquals(
                "application/json; charset=UTF-8",
                responseHeaders.getFirst("Content-Type")
        );

        String actualBody = responseBody.toString(StandardCharsets.UTF_8);

        VerifyResponse actual = new Gson()
                .fromJson(actualBody, VerifyResponse.class);

        Assertions.assertNotNull(actual);
        Assertions.assertEquals(expectedVerifyResult, actual.ok());

        verify(mockHMac).verify(msg, signature);
    }

    @Test
    void should_throw_wrong_contentType_exception() {
        var payload = getPayload(new VerifyRequest("hello", "world"));

        HttpExchange exchange = mock(HttpExchange.class);

        VerifyHandler verifyHandler = getHandler();

        when(exchange.getRequestBody()).thenReturn(payload);

        Assertions.assertThrows(InvalidContentTypeException.class, () -> verifyHandler.handle(exchange));
    }

    @Test
    void should_throw_invalid_json_exception_when_payload_is_not_valid_json() {
        var payload = getPayload("hello");

        HttpExchange exchange = mock(HttpExchange.class);
        VerifyHandler verifyHandler = getHandler();

        Headers headers = new Headers();
        headers.set("Content-Type", "application/json");

        when(exchange.getRequestHeaders()).thenReturn(headers);

        when(exchange.getRequestBody()).thenReturn(payload);

        ByteArrayOutputStream responseBody = new ByteArrayOutputStream();

        when(exchange.getResponseBody())
                .thenReturn(responseBody);

        Assertions.assertThrows(InvalidPayloadException.class, () -> verifyHandler.handle(exchange));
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
    void should_throw_invalid_msg_exception() throws IOException {
        VerifyRequest request = new VerifyRequest("msg", "signature");
        HttpExchange exchange = mock(HttpExchange.class);

        prepareTestData(request, exchange);

        VerifyHandler verifyHandler = getHandler();

        doThrow(InvalidMessageException.class)
                .when(validator)
                .validate(request);

        Assertions.assertThrows(
                InvalidMessageException.class,
                () -> verifyHandler.handle(exchange)
        );
    }

    @Test
    void should_throw_invalid_signature_exception() throws IOException {
        VerifyRequest request = new VerifyRequest("msg", "signature");
        HttpExchange exchange = mock(HttpExchange.class);

        prepareTestData(request, exchange);

        VerifyHandler verifyHandler = getHandler();

        doThrow(InvalidSignatureException.class)
                .when(validator)
                .validate(request);

        Assertions.assertThrows(
                InvalidSignatureException.class,
                () -> verifyHandler.handle(exchange)
        );
    }

    @Test
    void should_throw_invalid_body_length_exception() {
        VerifyRequest request = new VerifyRequest("msg", "signature");
        HttpExchange exchange = mock(HttpExchange.class);

        prepareTestData(request, exchange);

        VerifyHandler verifyHandler = getHandler();

        doThrow(InvalidMessageLengthException.class)
                .when(validator)
                .validate(request);

        Assertions.assertThrows(
                InvalidMessageLengthException.class,
                () -> verifyHandler.handle(exchange)
        );
    }

    @Test
    void should_throw_invalid_json_exception_when_payload_is_null() {
        SignRequest request = null;
        HttpExchange exchange = mock(HttpExchange.class);

        prepareTestData(request, exchange);

        VerifyHandler verifyHandler = getHandler();

        Assertions.assertThrows(
                InvalidPayloadException.class,
                () -> verifyHandler.handle(exchange)
        );
    }
}
