package ru.yandex.practicum.config;

import com.google.gson.Gson;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class SecretRotatorTest {
    @TempDir
    Path directory;

    private Path config(String secret) throws Exception {
        Path file = directory.resolve("config.json");

        Files.writeString(file, "{\"hmacAlg\":\"SHA256\",\"secret\":\"" + secret +
                "\",\"listenPort\":" + 8080 + ",\"maxMsgSizeBytes\":" + 1024 + "}");

        return file;
    }

    private String getConfigSecret(Path path) throws IOException {
        Config config = new Gson().fromJson(Files.readString(path, StandardCharsets.UTF_8), Config.class);
        return config.secret();
    }

    @Test
    void shouldRotateSecret() throws Exception {
        String initSecret = "bXktc2VjcmV0LWtleQ==";
        Path path = config(initSecret);

        SecretRotator.rotate(path.toString());

        String updatedSecret = getConfigSecret(path);
        Assertions.assertNotEquals(initSecret, updatedSecret);
        byte[] decoded = Base64.getDecoder().decode(updatedSecret);

        Assertions.assertEquals(32, decoded.length);
        Assertions.assertEquals(Base64.getEncoder().encodeToString(decoded), updatedSecret);
        Assertions.assertEquals(updatedSecret, ConfigReader.readConfig(path.toString()).secret());
    }
}
