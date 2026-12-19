package ru.yandex.practicum.http;

import ru.yandex.practicum.service.HmacService;
import ru.yandex.practicum.validator.PayloadValidator;

import java.io.IOException;

public class AppServer {
    public static Router getServer(PayloadValidator validator, HmacService hmacService, int port) throws IOException {
        var router = new Router(port);

        router
                .addPost("/sign", new SignHandler(hmacService, validator))
                .addPost("/verify", new VerifyHandler(hmacService, validator));

        return router;
    }
}
