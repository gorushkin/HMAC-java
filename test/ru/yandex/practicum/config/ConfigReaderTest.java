package ru.yandex.practicum.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigReaderTest {
    @TempDir
    Path directory;

    private Path config(String secret, int port, int maxSize) throws Exception {
        Path file = directory.resolve("config.json");
        Files.writeString(file, "{\"hmacAlg\":\"SHA256\",\"secret\":\"" + secret +
                "\",\"listenPort\":" + port + ",\"maxMsgSizeBytes\":" + maxSize + "}");
        return file;
    }

    @Test
    void acceptsValidConfig() throws Exception {
        Config config = ConfigReader.readConfig(config("bXktc2VjcmV0LWtleQ==", 8080, 1024).toString());
        assertEquals(8080, config.listenPort());
    }

    @Test
    void rejectsInvalidSecretAndSettings() throws Exception {
        assertThrows(ConfigReadException.class,
                () -> ConfigReader.readConfig(config("@@@", 8080, 1024).toString()));
        assertThrows(ConfigReadException.class,
                () -> ConfigReader.readConfig(config("bXktc2VjcmV0LWtleQ==", 0, 1024).toString()));
        assertThrows(ConfigReadException.class,
                () -> ConfigReader.readConfig(config("bXktc2VjcmV0LWtleQ==", 8080, 0).toString()));
    }
}
