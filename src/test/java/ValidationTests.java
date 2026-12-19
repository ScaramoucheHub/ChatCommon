import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.netology.chatcommon.Protocol;
import ru.netology.chatcommon.Validation;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ValidationTests {

    // тесты validateUsername
    @Test
    @DisplayName("Корректное имя → OK")
    void validUsernameTest() {
        assertEquals(Protocol.OK, Validation.validateUsername("Alice"));
    }

    @Test
    @DisplayName("Имя ровно 2 символа → OK")
    void usernameMinLengthTest() {
        String name = "Al";
        assertEquals(Protocol.OK, Validation.validateUsername(name));
    }

    @Test
    @DisplayName("Имя ровно MAX_USERNAME_LENGTH символов → OK")
    void usernameMaxLengthTest() {
        String name = "A".repeat(Protocol.MAX_USERNAME_LENGTH);
        assertEquals(Protocol.OK, Validation.validateUsername(name));
    }

    @Test
    @DisplayName("Имя длиннее MAX_USERNAME_LENGTH → err_invalid_username")
    void usernameTooLongTest() {
        String name = "A".repeat(Protocol.MAX_USERNAME_LENGTH + 1);
        assertEquals(Protocol.ERR_INVALID_USERNAME, Validation.validateUsername(name));
    }

    @Test
    @DisplayName("Имя короче 2 → err_invalid_username")
    void usernameTooShortTest() {
        String name = "A";
        assertEquals(Protocol.ERR_INVALID_USERNAME, Validation.validateUsername(name));
    }

    @Test
    @DisplayName("null → err_invalid_username")
    void usernameNullTest() {
        assertEquals(Protocol.ERR_INVALID_USERNAME, Validation.validateUsername(null));
    }

    @Test
    @DisplayName("Пустая строка → err_invalid_username")
    void usernameEmptyTest() {
        assertEquals(Protocol.ERR_INVALID_USERNAME, Validation.validateUsername(""));
    }


    // тесты validateMessage
    @Test
    @DisplayName("Корректный текст → OK")
    void validMessageTest() {
        assertEquals(Protocol.OK, Validation.validateMessage("Привет", Protocol.MESSAGE_MAX_SIZE));
    }

    @Test
    @DisplayName("Текст ровно maxMessageLength символов → OK")
    void messageAtMaxLengthTest() {
        String text = "a".repeat(Protocol.MESSAGE_MAX_SIZE);
        assertEquals(Protocol.OK, Validation.validateMessage(text, Protocol.MESSAGE_MAX_SIZE));
    }

    @Test
    @DisplayName("Текст длиннее maxMessageLength → err_message_too_long")
    void messageTooLongTest() {
        String text = "a".repeat(Protocol.MESSAGE_MAX_SIZE + 1);
        assertEquals(Protocol.ERR_MESSAGE_TOO_LONG, Validation.validateMessage(text, Protocol.MESSAGE_MAX_SIZE));
    }

    @Test
    @DisplayName("null → err_bad_request")
    void messageNullTest() {
        assertEquals(Protocol.ERR_BAD_REQUEST, Validation.validateMessage(null, Protocol.MESSAGE_MAX_SIZE));
    }

}
