package ru.yandex.practicum.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class HmacServiceTest {
    final String sign = "7jznq1GP0zdChWOOJ35Aj7mPYv2EqryEFcpVbFDeN_4";
    final String message = "transfer:1000:account123";
    final HmacService service = new HmacService("bXktc2VjcmV0LWtleQ==", HmacAlgorithm.SHA256);

    @Test
    void should_create_sign_with_sha256() throws NoSuchAlgorithmException, InvalidKeyException {
        String sign = service.sign(message);

        Assertions.assertEquals(this.sign, sign);
    }

    @Test
    void should_verify_sign() throws NoSuchAlgorithmException, InvalidKeyException {
        boolean verify = service.verify(message, sign);

        Assertions.assertTrue(verify);
    }

    @Test
    void should_not_verify_sign() throws NoSuchAlgorithmException, InvalidKeyException {
        String changedSignature = sign.substring(0, 42) + "8";
        boolean verify = service.verify(message, changedSignature);

        Assertions.assertFalse(verify);
    }
}
