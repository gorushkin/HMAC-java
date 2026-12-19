package ru.yandex.practicum.service;

public interface HmacOperations {
    String sign(String msg);
    boolean verify(String msg, String signature);
}
