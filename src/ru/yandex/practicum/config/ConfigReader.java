package ru.yandex.practicum.config;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigReader {
    public static Config readConfig(String filename) {
        File file = new File(filename);

        try (BufferedReader reader = Files.newBufferedReader(Path.of(file.getAbsolutePath()), StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder();

            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            Gson gson = new Gson();

            return gson.fromJson(sb.toString(), Config.class);

        } catch (IOException e) {
            throw new ConfigReadException("There was an error during config reading");
        }

    }
}
