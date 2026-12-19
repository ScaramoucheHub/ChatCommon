import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.netology.chatcommon.ChatMessage;
import ru.netology.chatcommon.ChatMessageFormatException;
import ru.netology.chatcommon.Protocol;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ProtocolTests {

    // тестирование метода parseMessage
    @Test
    @DisplayName("Корректное обычное сообщение")
    void parseRegularMessageTest() throws Exception {
        ChatMessage msg = Protocol.parseMessage("2026-12-13 12:34:56 [Alice] Привет");

        assertEquals("Alice", msg.getUsername());
        assertEquals("Привет", msg.getText());
        assertEquals(LocalDateTime.of(2026, 12, 13, 12, 34, 56), msg.getTimestamp());
    }

    @Test
    @DisplayName("Корректное сообщение NAME: имя")
    void parseNameMessageTest() throws Exception {
        ChatMessage msg = Protocol.parseMessage("2026-12-13 12:34:56 [Alice] NAME: имя");

        assertEquals("Alice", msg.getUsername());
        assertEquals("NAME: имя", msg.getText());
        assertNotNull(msg.getTimestamp());
    }

    @Test
    @DisplayName("Сообщение об ошибке от сервера")
    void parseServerErrorMessageTest() throws Exception {
        ChatMessage msg = Protocol.parseMessage("2026-12-13 12:34:56 [Server] err_username_taken");

        assertEquals("Server", msg.getUsername());
        assertEquals("err_username_taken", msg.getText());
    }

    @Test
    @DisplayName("Сообщение с пробелами вокруг времени и текста")
    void parseMessageWithExtraSpacesTest() throws Exception {
        ChatMessage msg = Protocol.parseMessage("  2026-12-13 12:34:56   [Alice]   Привет  ");

        assertEquals("Alice", msg.getUsername());
        assertEquals("Привет", msg.getText());
    }

    @Test
    @DisplayName("Пустой текст сообщения допустим")
    void parseMessageWithEmptyTextTest() throws Exception {
        ChatMessage msg = Protocol.parseMessage("2026-12-13 12:34:56 [Alice]");

        assertEquals("Alice", msg.getUsername());
        assertEquals("", msg.getText());
    }

    @Test
    @DisplayName("null → IllegalArgumentException")
    void parseMessageNullTest() {
        assertThrows(IllegalArgumentException.class, () -> Protocol.parseMessage(null));
    }

    @Test
    @DisplayName("Нет закрывающей скобки → ChatMessageFormatException")
    void parseMessageNoClosingBracketTest() {
        assertThrows(ChatMessageFormatException.class,
                () -> Protocol.parseMessage("2026-12-13 12:34:56 [Alice Привет"));
    }

    @Test
    @DisplayName("Неверный формат времени → err_invalid_timeformat")
    void parseMessageBadTimeFormatTest() {
        ChatMessageFormatException ex = assertThrows(ChatMessageFormatException.class,
                () -> Protocol.parseMessage("123456 [Alice] Привет"));
        assertEquals(Protocol.ERR_INVALID_TIMEFORMAT, ex.getMessage());
    }


    // тестирование метода parseName
    @Test
    @DisplayName("Извлекает имя после 'NAME:'")
    void parseNameSimpleTest() {
        assertEquals("имя", Protocol.parseName("NAME: имя"));
    }

    @Test
    @DisplayName("Убирает лишние пробелы вокруг имени")
    void parseNameTrimsSpacesTest() {
        assertEquals("имя", Protocol.parseName("NAME:    имя   "));
    }

    @Test
    @DisplayName("Имя с пробелами внутри сохраняется")
    void parseNameWithInnerSpacesTest() {
        assertEquals("Иван Иванов", Protocol.parseName("NAME: Иван Иванов"));
    }

    @Test
    @DisplayName("null → IllegalArgumentException")
    void parseNameNullTest() {
        assertThrows(IllegalArgumentException.class, () -> Protocol.parseName(null));
    }

    @Test
    @DisplayName("Строка без двоеточия → StringIndexOutOfBoundsException")
    void parseNameWithoutColonTest() {
        assertEquals("без двоеточия", Protocol.parseName("без двоеточия"));
    }


    // метод isError
    @Test
    @DisplayName("Корректный isError")
    void isErrorCorrectTest() {
        assertTrue(Protocol.isError("err_username_taken"));
    }

    @Test
    @DisplayName("Не корректный isError")
    void isErrorIncorrectTest() {
        assertFalse(Protocol.isError("username_taken"));
    }

    @Test
    @DisplayName("null → false")
    void isErrorNullTest() {
        assertFalse(Protocol.isError(null));
    }

    @Test
    @DisplayName("Пустая строка → false")
    void isErrorEmptyTest() {
        assertFalse(Protocol.isError(""));
    }
}
