package ru.yandex.practicum;

import ru.yandex.practicum.http.AppServer;

import java.io.IOException;

public class ServerHMAC {
   public static void main(String[] args) throws IOException {
        try {
            var server = AppServer.getServer(3333);
            server.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
