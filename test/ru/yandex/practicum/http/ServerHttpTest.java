package ru.yandex.practicum.http;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.service.HmacAlgorithm;
import ru.yandex.practicum.service.HmacService;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class ServerHttpTest {
    private Router server;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void start() throws IOException {
        server = AppServer.getServer(new PayloadValidator(64),
                new HmacService("bXktc2VjcmV0LWtleQ==", HmacAlgorithm.SHA256), 0);
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    private HttpResponse<String> post(String path, String contentType, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.httpServer.getAddress().getPort() + path))
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        if (contentType != null) {
            request.header("Content-Type", contentType);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    @Test
    void signsAndVerifies() throws Exception {
        var signed = post("/sign", "application/json", "{\"msg\":\"hello\"}");

        assertEquals(200, signed.statusCode());

        String signature = json(signed).get("signature").getAsString();

        assertEquals(43, signature.length());

        assertEquals(signature, json(post("/sign", "application/json", "{\"msg\":\"hello\"}"))
                .get("signature").getAsString());

        assertTrue(json(post("/verify", "application/json",
                "{\"msg\":\"hello\",\"signature\":\"" + signature + "\"}"))
                .get("ok").getAsBoolean());

        assertFalse(json(post("/verify", "application/json",
                "{\"msg\":\"hello!\",\"signature\":\"" + signature + "\"}"))
                .get("ok").getAsBoolean());
    }

    @Test
    void rejectsTamperedSignature() throws Exception {
        String signature = json(post("/sign", "application/json", "{\"msg\":\"hello\"}"))
                .get("signature").getAsString();

        byte[] changed = Base64.getUrlDecoder().decode(signature);

        changed[0] ^= 1;

        String changedSignature = Base64.getUrlEncoder().withoutPadding().encodeToString(changed);

        var response = post("/verify", "application/json",
                "{\"msg\":\"hello\",\"signature\":\"" + changedSignature + "\"}");

        assertEquals(200, response.statusCode());
        assertFalse(json(response).get("ok").getAsBoolean());
    }

    @Test
    void rejectsMalformedSignatureAndEmptyMessage() throws Exception {
        var malformedSignature = post("/verify", "application/json",
                "{\"msg\":\"hello\",\"signature\":\"@@@\"}");

        assertEquals(400, malformedSignature.statusCode());
        assertEquals("invalid_signature_format", json(malformedSignature).get("error").getAsString());

        var emptyMessage = post("/sign", "application/json", "{\"msg\":\"\"}");

        assertEquals(400, emptyMessage.statusCode());
        assertEquals("invalid_msg", json(emptyMessage).get("error").getAsString());
    }

    @Test
    void rejectsWrongContentTypeAndBadFields() throws Exception {
        var contentType = post("/sign", null, "{\"msg\":\"hello\"}");

        assertEquals(415, contentType.statusCode());
        assertEquals("invalid_content_type", json(contentType).get("error").getAsString());
        assertEquals(200, post("/sign", "application/json; charset=UTF-8", "{\"msg\":\"hello\"}").statusCode());

        var numericMessage = post("/sign", "application/json", "{\"msg\":123}");

        assertEquals(400, numericMessage.statusCode());
        assertEquals("invalid_msg", json(numericMessage).get("error").getAsString());
        assertEquals(400, post("/sign", "application/json", "{bad json").statusCode());
        assertEquals(400, post("/verify", "application/json", "{\"msg\":\"hello\",\"signature\":123}").statusCode());
        var invalidSignature = post("/verify", "application/json",
                "{\"msg\":\"hello\",\"signature\":\"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAB\"}");
        assertEquals(400, invalidSignature.statusCode());
        assertEquals("invalid_signature_format", json(invalidSignature).get("error").getAsString());
    }

    @Test
    void rejectsLenientJsonSyntax() throws Exception {
        for (String body : new String[]{"{msg:'hello'}", "{\"msg\":\"hello\",}"}) {
            var response = post("/sign", "application/json", body);
            assertEquals(400, response.statusCode());
            assertEquals("invalid_json", json(response).get("error").getAsString());
        }
    }

    @Test
    void returnsDocumentedRouteAndMethodErrors() throws Exception {
        var missingRoute = post("/missing", "application/json", "{\"msg\":\"hello\"}");
        assertEquals(404, missingRoute.statusCode());
        assertEquals("invalid_route", json(missingRoute).get("error").getAsString());

        HttpRequest get = HttpRequest.newBuilder(
                URI.create("http://localhost:" + server.httpServer.getAddress().getPort() + "/sign"))
                .GET().build();

        var wrongMethod = client.send(get, HttpResponse.BodyHandlers.ofString());
        assertEquals(405, wrongMethod.statusCode());
        assertEquals("invalid_method", json(wrongMethod).get("error").getAsString());
    }

    @Test
    void limitsMessageAndSignature() throws Exception {
        assertEquals(200, post("/sign", "application/json", "{\"msg\":\"" + "x".repeat(64) + "\"}").statusCode());
        assertEquals(413, post("/sign", "application/json", "{\"msg\":\"" + "x".repeat(65) + "\"}").statusCode());
        assertEquals(200, post("/sign", "application/json", "{\"msg\":\"" + "я".repeat(32) + "\"}").statusCode());
        assertEquals(413, post("/sign", "application/json", "{\"msg\":\"" + "я".repeat(33) + "\"}").statusCode());
        assertEquals(413, post("/verify", "application/json",
                "{\"msg\":\"hi\",\"signature\":\"" + "x".repeat(65) + "\"}").statusCode());
    }

    @Test
    void limitsWholeRequestBody() throws Exception {
        String extraField = "{\"msg\":\"hi\",\"extra\":\"" + "x".repeat(700) + "\"}";
        var signResponse = post("/sign", "application/json", extraField);
        assertEquals(413, signResponse.statusCode());
        assertEquals("invalid_body_length", json(signResponse).get("error").getAsString());

        String verifyBody = "{\"msg\":\"hi\",\"signature\":\"" + "x".repeat(43) +
                "\",\"extra\":\"" + "x".repeat(700) + "\"}";
        assertEquals(413, post("/verify", "application/json", verifyBody).statusCode());

        String escapedMessage = "{\"msg\":\"" + "\\u0061".repeat(64) + "\"}";
        assertEquals(200, post("/sign", "application/json", escapedMessage).statusCode());
    }
}
