package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.codec.HmacService;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.SignResponse;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.IOException;

class SignHandler extends BaseHttpHandler {
    final HmacService hmac;
    final PayloadValidator validator;

    SignHandler(HmacService hmac, PayloadValidator validator) {
        super();
        this.hmac = hmac;
        this.validator = validator;
    }


    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        validateContentType(httpExchange);

        SignRequest signRequest = parseRequestBody(httpExchange, SignRequest.class);

        validator.validate(signRequest);

        SignResponse response = getResponse(signRequest);
        sendResponseWithBody(response, httpExchange, 200);

    }

    private SignResponse getResponse(SignRequest message) {
        String signature = hmac.sign(message.msg());
        return new SignResponse(signature);
    }
}
