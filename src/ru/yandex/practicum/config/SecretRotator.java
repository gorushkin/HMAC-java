package ru.yandex.practicum.config;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;

public class SecretRotator {
    static String filename = "config.json";

    static public void main(String[] args) {
        try {
            rotate(filename);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void rotate(String filename)  {
        Config config = readConfig(filename);

        String nextSecret = getNextSecret();

        Config nextConfig = new Config(config.hmacAlg(), nextSecret, config.listenPort(), config.maxMsgSizeBytes());

        updateConfig(nextConfig, filename);
    }

    private static Config readConfig(String filename)  {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, Config.class);
        } catch (JsonSyntaxException | IOException e) {
            throw new RuntimeException("Error reading config file: " + filename, e);
        }
    }

    private static String getNextSecret() {
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);

        return Base64.getEncoder().encodeToString(secret);
    }

    private static void updateConfig(Config nextConfig, String filename) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filename, false)) {
            gson.toJson(nextConfig, writer);
            System.out.println("Updated config file: " + filename);
        } catch (IOException e) {
            throw new RuntimeException("Error updating config file: " + filename, e);
        }
    }
}
