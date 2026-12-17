package ru.yandex.practicum.codec;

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
