package ru.yandex.practicum.service;

import ru.yandex.practicum.codec.Codec;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class HmacService implements HmacOperations {
    final byte[] secret;
    final HmacAlgorithm algorithm;

    public HmacService(String secret,  HmacAlgorithm algorithm) {
        this.secret = Base64.getDecoder().decode(secret);
        this.algorithm = algorithm;
    }

    private byte[] calculateHmac(String msg) {
        try {
            Mac mac = Mac.getInstance(this.algorithm.getAlgorithm());
            mac.init(new SecretKeySpec(secret, this.algorithm.getAlgorithm()));
            return mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new HmacException(e.getMessage());
        }
    }

    public String sign(String msg) {
        return Codec.encode(calculateHmac(msg));
    }

    public boolean verify(String msg, String signature) {
        return MessageDigest.isEqual(calculateHmac(msg), Codec.decode(signature));
    }
}
