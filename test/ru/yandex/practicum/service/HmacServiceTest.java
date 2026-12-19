package ru.yandex.practicum.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.codec.Codec;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class HmacServiceTest {
    final String sign = "7jznq1GP0zdChWOOJ35Aj7mPYv2EqryEFcpVbFDeN_4";
    final String message = "transfer:1000:account123";
    final HmacService service = new HmacService("bXktc2VjcmV0LWtleQ==", HmacAlgorithm.SHA256);

    @Test
    void signsWithSha256() throws NoSuchAlgorithmException, InvalidKeyException {
        String sign = service.sign(message);

        Assertions.assertEquals(this.sign, sign);
    }

    @Test
    void verifiesValidSignature() throws NoSuchAlgorithmException, InvalidKeyException {
        boolean verify = service.verify(message, sign);

        Assertions.assertTrue(verify);
    }

    @Test
    void rejectsSignatureFromAnotherMessage() throws NoSuchAlgorithmException, InvalidKeyException {
        String otherSignature = service.sign(message + "!");
        Assertions.assertFalse(service.verify(message, otherSignature));
    }

    @Test
    void rejectsSignaturesWithFirstOrLastByteChanged() {
        byte[] signature = Codec.decode(sign);

        signature[0] ^= 1;
        Assertions.assertFalse(service.verify(message, Codec.encode(signature)), "first byte changed");

        signature[0] ^= 1;
        signature[signature.length - 1] ^= 1;
        Assertions.assertFalse(service.verify(message, Codec.encode(signature)), "last byte changed");
    }
}
