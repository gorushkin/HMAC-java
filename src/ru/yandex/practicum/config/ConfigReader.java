package ru.yandex.practicum.config;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.logging.Logger;

public class ConfigReader {
    private static final Logger log = Logger.getLogger(ConfigReader.class.getName());

    public static Config readConfig(String filename) {
        Path path = Path.of(filename);

        try {
            Config config = new Gson().fromJson(Files.readString(path, StandardCharsets.UTF_8), Config.class);

            validate(config);

            log.info("Configuration loaded: hmacAlg=" + config.hmacAlg()
                    + ", secret=[hidden_secret]"
                    + ", listenPort=" + config.listenPort()
                    + ", maxMsgSizeBytes=" + config.maxMsgSizeBytes());

            return config;
        } catch (IOException e) {
            throw new ConfigReadException("config_error: cannot read config.json");
        } catch (JsonParseException e) {
            throw new ConfigReadException("config_error: invalid config.json");
        }
    }

    private static void validate(Config config) {
        if (config == null || !"SHA256".equals(config.hmacAlg()) ||
                config.listenPort() < 1 || config.listenPort() > 65535 ||
                config.maxMsgSizeBytes() <= 0) {
            throw new ConfigReadException("config_error: invalid settings");
        }

        if (config.secret() == null) {
            throw new ConfigReadException("config_error: invalid secret");
        }

        try {
            if (Base64.getDecoder().decode(config.secret()).length == 0) {
                throw new ConfigReadException("config_error: invalid secret");
            }
        } catch (IllegalArgumentException e) {
            throw new ConfigReadException("config_error: invalid secret");
        }
    }
}
