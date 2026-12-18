package ru.yandex.practicum.codec;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.http.exception.InvalidSignatureException;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class CodecTest {
    @Test
    void encodesAndDecodesSha256Signature() {
        byte[] signature = new byte[32];
        Arrays.fill(signature, (byte) 0xff);

        String encoded = Codec.encode(signature);

        assertEquals(43, encoded.length());
        assertFalse(encoded.contains("="));
        assertFalse(encoded.contains("+") || encoded.contains("/"));
        assertArrayEquals(signature, Codec.decode(encoded));
    }

    @Test
    void rejectsInvalidSignatureFormat() {
        for (String signature : new String[]{"", "@@@", "a".repeat(42),
                "+" + "A".repeat(42), "/" + "A".repeat(42), "A".repeat(43) + "="}) {
            assertThrows(InvalidSignatureException.class, () -> Codec.decode(signature));
        }
        assertThrows(InvalidSignatureException.class, () -> Codec.decode(null));
    }

    @Test
    void rejectsNonCanonicalBase64Url() {
        assertThrows(InvalidSignatureException.class,
                () -> Codec.decode("A".repeat(42) + "B"));
    }
}
