package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ServerHMACTest {
    @TempDir
    Path directory;

    @Test
    void doesNotStartWithInvalidSecret() throws Exception {
        Files.writeString(directory.resolve("config.json"),
                "{\"hmacAlg\":\"SHA256\",\"secret\":\"@@@\"," +
                        "\"listenPort\":8080,\"maxMsgSizeBytes\":1024}");

        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String[] entries = System.getProperty("java.class.path").split(File.pathSeparator);
        String[] absoluteEntries = new String[entries.length];

        for (int i = 0; i < entries.length; i++) {
            absoluteEntries[i] = Path.of(entries[i]).toAbsolutePath().toString();
        }

        String classpath = String.join(File.pathSeparator, absoluteEntries);

        Process process = new ProcessBuilder(java, "-cp", classpath, ServerHMAC.class.getName())
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .start();

        try {
            assertTrue(process.waitFor(10, TimeUnit.SECONDS), "Server did not stop after config error");

            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String log = Files.readString(directory.resolve("app.log"), StandardCharsets.UTF_8);

            assertNotEquals(0, process.exitValue());
            assertTrue(log.contains("config_error: invalid secret"), log);
            assertFalse(output.contains("config_error: invalid secret"), output);
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }
}
