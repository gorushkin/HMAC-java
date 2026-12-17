package ru.yandex.practicum.codec;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class HmacService {
    final byte[] secret;
    final HmacAlgorithm algorithm;

    public HmacService(String secret,  HmacAlgorithm algorithm) {
        this.secret = Base64.getDecoder().decode(secret);
        this.algorithm = algorithm;
    }

    public String sign(String msg) {
        try {
            Mac mac = Mac.getInstance(this.algorithm.getAlgorithm());
            mac.init(new SecretKeySpec(secret, this.algorithm.getAlgorithm()));
            byte[] sig = mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(sig);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new HmacException(e.getMessage());
        }
    }

    public Boolean verify(String msg, String signature) {
        String calculatedSign = sign(msg);
        return MessageDigest.isEqual(calculatedSign.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8));
    }
}
