package ru.yandex.practicum;

import ru.yandex.practicum.codec.HmacAlgorithm;
import ru.yandex.practicum.codec.HmacService;
import ru.yandex.practicum.config.Config;
import ru.yandex.practicum.config.ConfigReader;
import ru.yandex.practicum.http.AppServer;
import ru.yandex.practicum.validator.PayloadValidator;

public class ServerHMAC {
    public static void main(String[] args) {
        Config config = ConfigReader.readConfig("config.json");

        PayloadValidator validator = new PayloadValidator(config.maxMsgSizeBytes());
        HmacService hmacService = new HmacService(config.secret(), HmacAlgorithm.valueOf(config.hmacAlg()));

        try {
            var server = AppServer.getServer(
                    validator,
                    hmacService,
                    config.listenPort()
            );
            server.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
