package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.http.exception.ErrorCode;
import ru.yandex.practicum.http.exception.InvalidObjectException;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.SignResponse;
import ru.yandex.practicum.service.HmacServiceInterface;

import java.io.IOException;

class SignHandler extends BaseHttpHandler {
    HmacServiceInterface hmac;

    SignHandler(int maxMsgSizeBytes, HmacServiceInterface hmac) {
        super(maxMsgSizeBytes);
        this.hmac = hmac;
    }

    private void validatePayload(SignRequest request) {
        if (request == null || request.msg() == null || request.msg().isEmpty()) {
            throw new InvalidObjectException(ErrorCode.invalid_msg);
        }
    }

    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        validateContentType(httpExchange);

        SignRequest signRequest = parseRequestBody(httpExchange, SignRequest.class);
        validatePayload(signRequest);
        validatePayloadSize(signRequest.msg());

        SignResponse response = getResponse(signRequest);

        sendResponseWithBody(response, httpExchange, 200);
    }

    private SignResponse getResponse(SignRequest message) {
        String signature = hmac.sign(message.msg());
        return new SignResponse(signature);
    }
}
