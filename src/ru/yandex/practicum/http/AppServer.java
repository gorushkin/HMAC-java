package ru.yandex.practicum.http;

import ru.yandex.practicum.service.HmacService;

import java.io.IOException;

public class AppServer {
    public static Router getServer(int port) throws IOException {
        var router = new Router(port);

        router
            .addPost("/sign", new SignHandler(new HmacService()))
            .addPost("/verify", new VerifyHandler());

        return router;
    }
}
