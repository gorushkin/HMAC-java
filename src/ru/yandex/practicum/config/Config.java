package ru.yandex.practicum.config;

public record Config(
        String hmacAlg,
        String secret,
        int listenPort,
        int maxMsgSizeBytes
) {
}
