package ru.yandex.practicum.codec;

import ru.yandex.practicum.http.exception.InvalidSignatureException;

import java.util.Base64;
import java.util.regex.Pattern;

public class Codec {
    private static final Pattern SIGNATURE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{43}");

    static public String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static public byte[] decode(String plainText) {
        if (plainText == null || plainText.isEmpty() || !SIGNATURE_PATTERN.matcher(plainText).matches()) {
            throw new InvalidSignatureException();
        }

        try {

            byte[] decoded = Base64.getUrlDecoder().decode(plainText);

            if (decoded.length != 32) {
                throw new InvalidSignatureException();
            }

            String canonical = Base64.getUrlEncoder().withoutPadding().encodeToString(decoded);
            if (!canonical.equals(plainText)) {
                throw new InvalidSignatureException();
            }

            return decoded;
        } catch (IllegalArgumentException e) {
            throw new InvalidSignatureException();
        }

    }
}
