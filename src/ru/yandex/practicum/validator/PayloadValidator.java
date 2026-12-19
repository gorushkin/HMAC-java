package ru.yandex.practicum.validator;

import ru.yandex.practicum.http.exception.InvalidMessageException;
import ru.yandex.practicum.http.exception.InvalidMessageLengthException;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.VerifyRequest;

import java.nio.charset.StandardCharsets;

public class PayloadValidator {
    private final int maxMsgSizeBytes;

    public PayloadValidator(int maxMsgSizeBytes) {
        this.maxMsgSizeBytes = maxMsgSizeBytes;
    }

    public int maxBodySizeBytes() {
        return (int) Math.min((long) Integer.MAX_VALUE - 1, 6L * maxMsgSizeBytes + 256);
    }

    private void maxSizeValidator(String msg) {
        int sizeBytes = msg.getBytes(StandardCharsets.UTF_8).length;

        if (sizeBytes > maxMsgSizeBytes) {
            throw new InvalidMessageLengthException();
        }
    }

    private void validateMessage(String msg) {
        if (msg == null || msg.isEmpty()) {
            throw new InvalidMessageException();
        }
    }

    private void validateSignature(String signature) {
        if (signature != null && signature.getBytes(StandardCharsets.UTF_8).length > maxMsgSizeBytes) {
            throw new InvalidMessageLengthException();
        }
    }

    public void validate(SignRequest request) {
        validateMessage(request.msg());
        maxSizeValidator(request.msg());
    }

    public void validate(VerifyRequest request) {
        validateMessage(request.msg());
        maxSizeValidator(request.msg());
        validateSignature(request.signature());
    }
}
