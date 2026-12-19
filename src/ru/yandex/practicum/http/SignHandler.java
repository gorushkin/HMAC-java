package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.service.HmacOperations;
import ru.yandex.practicum.http.exception.HttpException;
import ru.yandex.practicum.http.exception.InvalidMessageException;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.SignResponse;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

class SignHandler extends BaseHttpHandler {
    private static final Logger log = Logger.getLogger(SignHandler.class.getName());
    final HmacOperations hmac;
    final PayloadValidator validator;

    SignHandler(HmacOperations hmac, PayloadValidator validator) {
        super();
        this.hmac = hmac;
        this.validator = validator;
    }

    private String getLogMessage(String text) {
        return "POST /sign " + text;
    }

    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        log.info(getLogMessage("request received"));
        try {
            validateContentType(httpExchange);

            SignRequest signRequest = parseSignRequest(httpExchange);

            log.info(getLogMessage("messageSizeBytes=" + signRequest.msg().getBytes(StandardCharsets.UTF_8).length));

            validator.validate(signRequest);

            SignResponse response = getResponse(signRequest);
            sendResponseWithBody(response, httpExchange, 200);

            log.info(getLogMessage("signed successfully"));
        } catch (HttpException e) {
            log.log(Level.INFO, getLogMessage("rejected: " + e.getErrorCode()));
            throw e;
        } catch (IOException | RuntimeException e) {
            log.log(Level.SEVERE, getLogMessage("failed: " + e.getClass().getSimpleName()));
            throw e;
        }
    }

    private SignRequest parseSignRequest(HttpExchange httpExchange) {
        var body = parseRequestBody(httpExchange, validator.maxBodySizeBytes());
        return new SignRequest(requireString(body, "msg", new InvalidMessageException()));
    }

    private SignResponse getResponse(SignRequest message) {
        String signature = hmac.sign(message.msg());
        return new SignResponse(signature);
    }
}
