package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.codec.HmacService;
import ru.yandex.practicum.model.VerifyRequest;
import ru.yandex.practicum.model.VerifyResponse;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.IOException;

class VerifyHandler extends BaseHttpHandler {
    final PayloadValidator validator;
    HmacService hmac;

    VerifyHandler(HmacService hmac, PayloadValidator validator) {
        super();
        this.hmac = hmac;
        this.validator = validator;
    }

    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        validateContentType(httpExchange);

        VerifyRequest verifyRequest = parseRequestBody(httpExchange, VerifyRequest.class);
        validator.validate(verifyRequest);


        VerifyResponse response = getResponse(verifyRequest);

        sendResponseWithBody(response, httpExchange, 200);
    }

    private VerifyResponse getResponse(VerifyRequest data) {
        Boolean verifyResult = hmac.verify(data.msg(), data.signature());
        return new VerifyResponse(verifyResult);
    }
}
