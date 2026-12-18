package ru.yandex.practicum.service;

public enum HmacAlgorithm {
    SHA256("HmacSHA256");

    private final String algorithm;

    HmacAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public String getAlgorithm() {
        return algorithm;
    }
}
