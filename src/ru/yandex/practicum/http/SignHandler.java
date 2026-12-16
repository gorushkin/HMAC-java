package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.SignResponse;
import ru.yandex.practicum.service.HmacServiceInterface;

import java.io.IOException;

class SignHandler extends BaseHttpHandler {
    HmacServiceInterface hmac;

    SignHandler(HmacServiceInterface hmac) {
        this.hmac = hmac;
    }

    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        validateContentType(httpExchange);

        SignRequest signRequest = parseRequestBody(httpExchange, SignRequest.class);

        SignResponse response = getResponse(signRequest);

        sendResponseWithBody(response, httpExchange, 200);
    }

    private SignResponse getResponse(SignRequest message) {
        String signature = hmac.sign(message.msg());
        return new SignResponse(signature);
    }
}
