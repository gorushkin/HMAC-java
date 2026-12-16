package ru.yandex.practicum;

import ru.yandex.practicum.config.Config;
import ru.yandex.practicum.config.ConfigReader;
import ru.yandex.practicum.http.AppServer;

import java.io.IOException;

public class ServerHMAC {
    public static void main(String[] args) {
        Config config = ConfigReader.readConfig("config.json");

        try {
            var server = AppServer.getServer(
                    config.maxMsgSizeBytes(),
                    config.listenPort()
            );
            server.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
