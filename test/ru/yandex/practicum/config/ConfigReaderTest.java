package ru.yandex.practicum.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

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
    void logsSettingsWithMaskedSecret() throws Exception {
        String secret = "bXktc2VjcmV0LWtleQ==";
        List<String> messages = new ArrayList<>();
        Logger logger = Logger.getLogger(ConfigReader.class.getName());
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                messages.add(record.getMessage());
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        logger.addHandler(handler);
        try {
            ConfigReader.readConfig(config(secret, 8080, 1024).toString());
        } finally {
            logger.removeHandler(handler);
        }

        assertEquals(1, messages.size());
        String message = messages.get(0);
        assertTrue(message.contains("hmacAlg=SHA256"));
        assertTrue(message.contains("secret=[hidden_secret]"));
        assertTrue(message.contains("listenPort=8080"));
        assertTrue(message.contains("maxMsgSizeBytes=1024"));
        assertFalse(message.contains(secret));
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
