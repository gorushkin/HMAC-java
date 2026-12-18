package ru.yandex.practicum.validator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.http.exception.InvalidMessageException;
import ru.yandex.practicum.http.exception.InvalidMessageLengthException;
import ru.yandex.practicum.http.exception.InvalidSignatureException;
import ru.yandex.practicum.model.SignRequest;
import ru.yandex.practicum.model.VerifyRequest;

public class PayloadValidatorTest {
    @Test
    void should_not_throw_exception_if_sign_request_is_valid() {
        PayloadValidator validator = new PayloadValidator(15);
        SignRequest request = new SignRequest("wewew");

        Assertions.assertDoesNotThrow(() -> validator.validate(request));
    }

    @Test
    void should_throw_exception_if_message_is_long() {
        PayloadValidator validator = new PayloadValidator(15);
        SignRequest request = new SignRequest("12".repeat(50));

        Assertions.assertThrows(InvalidMessageLengthException.class, () -> validator.validate(request));
    }

    @Test
    void should_throw_invalidObjectException_if_request_empty() {
        PayloadValidator validator = new PayloadValidator(1024);

        SignRequest request = new SignRequest("");

        Assertions.assertThrows(InvalidMessageException.class, () -> validator.validate(request));
    }

    @Test
    void should_throw_invalidObjectException_if_message_is_null() {
        PayloadValidator validator = new PayloadValidator(1024);

        SignRequest request = new SignRequest(null);

        Assertions.assertThrows(InvalidMessageException.class, () -> validator.validate(request));
    }

    @Test
    void should_not_throw_exception_if_verify_request_is_valid() {
        PayloadValidator validator = new PayloadValidator(100);

        String signature1 = "7jznq1GP0zdChWOOJ35Aj7mPYv2EqryEFcpVbFDeN_4";
        String signature2 = "-AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        String signature3 = "_AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        String signature4 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopQ";

        String[] signatures = new String[]{signature1, signature2, signature3, signature4};

        for (String signature : signatures) {
            VerifyRequest request = new VerifyRequest("wewew", signature);
            Assertions.assertDoesNotThrow(() -> validator.validate(request));
        }
    }

    @Test
    void should_throw_exception_if_verify_signature_is_empty() {
        PayloadValidator validator = new PayloadValidator(100);

        String signature1 = null;
        String signature2 = "";
        String signature3 = "  ";

        String[] signatures = new String[]{signature1, signature2, signature3};

        for (String signature : signatures) {
            VerifyRequest request = new VerifyRequest("wewew", signature);
            Assertions.assertThrows(InvalidSignatureException.class,() -> validator.validate(request));
        }
    }

    @Test
    void should_throw_exception_if_verify_signature_is_invalid() {
        PayloadValidator validator = new PayloadValidator(100);

        String signature1 = "+AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        String signature2 = "/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        String signature3 = "@AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        String signature4 = "A AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        String signature5 = "ЯAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        String signature6 = "A=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";

        String[] signatures = new String[]{signature1,
                signature2, signature3,  signature4, signature5, signature6};

        for (String signature : signatures) {
            VerifyRequest request = new VerifyRequest("wewew", signature);
            Assertions.assertThrows(InvalidSignatureException.class,() -> validator.validate(request));
        }
    }

    @Test
    void should_throw_exception_if_verify_signature_with_padding() {
        PayloadValidator validator = new PayloadValidator(100);

        String signature1 = "+AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";
        String signature2 = "/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA==";

        String[] signatures = new String[]{signature1, signature2};

        for (String signature : signatures) {
            VerifyRequest request = new VerifyRequest("wewew", signature);
            Assertions.assertThrows(InvalidSignatureException.class,() -> validator.validate(request));
        }
    }
}
