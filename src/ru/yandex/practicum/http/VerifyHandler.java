package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.service.HmacOperations;
import ru.yandex.practicum.http.exception.HttpException;
import ru.yandex.practicum.http.exception.InvalidMessageException;
import ru.yandex.practicum.http.exception.InvalidSignatureException;
import ru.yandex.practicum.model.VerifyRequest;
import ru.yandex.practicum.model.VerifyResponse;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

class VerifyHandler extends BaseHttpHandler {
    private static final Logger log = Logger.getLogger(VerifyHandler.class.getName());
    final PayloadValidator validator;
    HmacOperations hmac;

    VerifyHandler(HmacOperations hmac, PayloadValidator validator) {
        super();
        this.hmac = hmac;
        this.validator = validator;
    }

    private String getLogMessage(String text) {
        return "POST /verify " + text;
    }

    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        log.info(getLogMessage("request received"));
        try {
            validateContentType(httpExchange);

            VerifyRequest verifyRequest = parseVerifyRequest(httpExchange);
            log.info(getLogMessage("messageSizeBytes=" + verifyRequest.msg().getBytes(StandardCharsets.UTF_8).length));
            validator.validate(verifyRequest);

            VerifyResponse response = getResponse(verifyRequest);

            sendResponseWithBody(response, httpExchange, 200);
            log.info(getLogMessage("completed ok=" + response.ok()));
        } catch (HttpException e) {
            log.log(Level.INFO, getLogMessage("rejected: " + e.getErrorCode()));
            throw e;
        } catch (IOException | RuntimeException e) {
            log.log(Level.SEVERE, getLogMessage("failed: " + e.getClass().getSimpleName()));
            throw e;
        }
    }

    private VerifyRequest parseVerifyRequest(HttpExchange httpExchange) {
        var body = parseRequestBody(httpExchange, validator.maxBodySizeBytes());
        String msg = requireString(body, "msg", new InvalidMessageException());
        String signature = requireString(body, "signature", new InvalidSignatureException());
        return new VerifyRequest(msg, signature);
    }

    private VerifyResponse getResponse(VerifyRequest data) {
        Boolean verifyResult = hmac.verify(data.msg(), data.signature());
        return new VerifyResponse(verifyResult);
    }
}
