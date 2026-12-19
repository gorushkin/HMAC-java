package ru.yandex.practicum.config;

public class ConfigReadException extends RuntimeException {
    public ConfigReadException(String message) {
        super(message);
    }
}
