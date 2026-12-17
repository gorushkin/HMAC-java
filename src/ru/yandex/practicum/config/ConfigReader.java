package ru.yandex.practicum.config;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

public class ConfigReader {
    private static final Logger log = Logger.getLogger(ConfigReader.class.getName());

    public static Config readConfig(String filename) {
        File file = new File(filename);

        try (BufferedReader reader = Files.newBufferedReader(Path.of(file.getAbsolutePath()), StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder();

            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            Gson gson = new Gson();
            log.info("Configuration loaded from " + filename);
            return gson.fromJson(sb.toString(), Config.class);
        } catch (IOException e) {
            throw new ConfigReadException("There was an error during config reading");
        }

    }
}
