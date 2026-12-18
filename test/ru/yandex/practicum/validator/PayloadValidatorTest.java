package ru.yandex.practicum.validator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.http.exception.InvalidMessageException;
import ru.yandex.practicum.http.exception.InvalidMessageLengthException;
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
    void should_accept_verify_request_within_size_limit() {
        PayloadValidator validator = new PayloadValidator(100);
        VerifyRequest request = new VerifyRequest("wewew", "signature");
        Assertions.assertDoesNotThrow(() -> validator.validate(request));
    }

    @Test
    void should_reject_signature_above_size_limit() {
        PayloadValidator validator = new PayloadValidator(43);
        VerifyRequest request = new VerifyRequest("wewew", "x".repeat(44));
        Assertions.assertThrows(InvalidMessageLengthException.class, () -> validator.validate(request));
    }
}
