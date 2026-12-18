package ru.yandex.practicum;

import ru.yandex.practicum.service.HmacAlgorithm;
import ru.yandex.practicum.service.HmacService;
import ru.yandex.practicum.config.Config;
import ru.yandex.practicum.config.ConfigReader;
import ru.yandex.practicum.config.ConfigReadException;
import ru.yandex.practicum.http.AppServer;
import ru.yandex.practicum.logger.LoggerConfig;
import ru.yandex.practicum.validator.PayloadValidator;

import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerHMAC {
    private static final Logger log = Logger.getLogger(ServerHMAC.class.getName());

    public static void main(String[] args) {
        LoggerConfig.setup();

        log.info("Application starting");

        String startupStage = "configuration";

        try {
            Config config = ConfigReader.readConfig("config.json");
            PayloadValidator validator = new PayloadValidator(config.maxMsgSizeBytes());
            HmacAlgorithm algorithm = HmacAlgorithm.valueOf(config.hmacAlg());

            log.log(Level.INFO, "HMAC algorithm={0}, maxMsgSizeBytes={1}",
                    new Object[]{algorithm, config.maxMsgSizeBytes()});

            startupStage = "HMAC initialization";
            HmacService hmacService = new HmacService(config.secret(), algorithm);

            startupStage = "HTTP server initialization";
            var server = AppServer.getServer(
                    validator,
                    hmacService,
                    config.listenPort()
            );
            server.start();
        } catch (ConfigReadException e) {
            log.severe(e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            log.severe("Application failed during " + startupStage + ": " + e.getClass().getSimpleName());
            System.exit(1);
        }
    }
}
