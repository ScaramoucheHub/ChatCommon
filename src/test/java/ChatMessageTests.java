import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.netology.chatcommon.ChatMessage;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ChatMessageTests {
    private static final LocalDateTime TEST_TIME =
            LocalDateTime.of(2026, 12, 13, 12, 34, 56);

    @Test
    @DisplayName("Конструктор с тремя аргументами сохраняет поля")
    void threeArgConstructorTest() {
        ChatMessage msg = new ChatMessage("Alice", "Привет", TEST_TIME);

        assertEquals("Alice", msg.getUsername());
        assertEquals("Привет", msg.getText());
        assertEquals(TEST_TIME, msg.getTimestamp());
    }

    @Test
    @DisplayName("Конструктор с двумя аргументами ")
    void twoArgConstructorTest() {
        LocalDateTime before = LocalDateTime.now();
        ChatMessage msg = new ChatMessage("Alice", "Привет");
        LocalDateTime after = LocalDateTime.now();

        assertEquals("Alice", msg.getUsername());
        assertEquals("Привет", msg.getText());
        assertNotNull(msg.getTimestamp());
        assertFalse(msg.getTimestamp().isBefore(before));
        assertFalse(msg.getTimestamp().isAfter(after));
    }

    @Test
    @DisplayName("null username → NullPointerException")
    void nullUsernameTest() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new ChatMessage(null, "Привет", TEST_TIME));
        assertEquals("username", ex.getMessage());
    }

    @Test
    @DisplayName("null text → NullPointerException")
    void nullTextTest() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new ChatMessage("Alice", null, TEST_TIME));
        assertEquals("text", ex.getMessage());
    }

    @Test
    @DisplayName("null timestamp → NullPointerException")
    void nullTimestampTest() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new ChatMessage("Alice", "Привет", null));
        assertEquals("timestamp", ex.getMessage());
    }

    @Test
    @DisplayName("Конструктор с двумя аргументами: null username → NullPointerException")
    void twoArgConstructorNullUsernameTest() {
        assertThrows(NullPointerException.class,
                () -> new ChatMessage(null, "Привет"));
    }

    @Test
    @DisplayName("Конструктор с двумя аргументами: null text → NullPointerException")
    void twoArgConstructorNullTextTest() {
        assertThrows(NullPointerException.class,
                () -> new ChatMessage("Alice", null));
    }

    // метод formatForBroadcast
    @Test
    @DisplayName("Формат: 'yyyy-MM-dd HH:mm:ss [username] text'")
    void formatForBroadcastRegularTest() {
        ChatMessage msg = new ChatMessage("Alice", "Привет", TEST_TIME);

        assertEquals("2026-12-13 12:34:56 [Alice] Привет", msg.formatForBroadcast());
    }

    @Test
    @DisplayName("Сообщение об ошибке от сервера")
    void formatForBroadcastServerErrorTest() {
        ChatMessage msg = new ChatMessage("Server", "err_username_taken", TEST_TIME);

        assertEquals("2026-12-13 12:34:56 [Server] err_username_taken",
                msg.formatForBroadcast());
    }

    @Test
    @DisplayName("Пустой текст сообщения")
    void formatForBroadcastEmptyTextTest() {
        ChatMessage msg = new ChatMessage("Alice", "", TEST_TIME);

        assertEquals("2026-12-13 12:34:56 [Alice] ", msg.formatForBroadcast());
    }

    @Test
    @DisplayName("Текст с несколькими пробелами и знаками препинания")
    void formatForBroadcastTextWithSpacesTest() {
        ChatMessage msg = new ChatMessage("Alice", "Привет,   мир!", TEST_TIME);

        assertEquals("2026-12-13 12:34:56 [Alice] Привет,   мир!",
                msg.formatForBroadcast());
    }


    // метод formatForLog
    @Test
    @DisplayName("Формат с направлением SENT")
    void formatForLogSentTest() {
        ChatMessage msg = new ChatMessage("alice", "Привет", TEST_TIME);

        assertEquals("SENT 2026-12-13 12:34:56 [alice] Привет",
                msg.formatForLog("SENT"));
    }

    @Test
    @DisplayName("Формат с направлением RECEIVED")
    void formatForLogReceivedTest() {
        ChatMessage msg = new ChatMessage("bob", "Пока", TEST_TIME);

        assertEquals("RECEIVED 2026-12-13 12:34:56 [bob] Пока",
                msg.formatForLog("RECEIVED"));
    }

    @Test
    @DisplayName("Произвольное направление сохраняется как есть")
    void formatForLogCustomDirectionTest() {
        ChatMessage msg = new ChatMessage("alice", "Привет", TEST_TIME);

        assertEquals("DEBUG 2026-12-13 12:34:56 [alice] Привет",
                msg.formatForLog("DEBUG"));
    }

    @Test
    @DisplayName("Пустое направление → строка начинается с пробела")
    void formatForLogEmptyDirectionTest() {
        ChatMessage msg = new ChatMessage("alice", "Привет", TEST_TIME);

        assertEquals(" 2026-12-13 12:34:56 [alice] Привет",
                msg.formatForLog(""));
    }

    @Test
    @DisplayName("Направление null → в строке 'null' (конкатенация)")
    void formatForLogNullDirectionTest() {
        ChatMessage msg = new ChatMessage("alice", "Привет", TEST_TIME);

        assertEquals("null 2026-12-13 12:34:56 [alice] Привет",
                msg.formatForLog(null));
    }

    @Test
    @DisplayName("Пустой текст сообщения")
    void formatForLogEmptyTextTest() {
        ChatMessage msg = new ChatMessage("alice", "", TEST_TIME);

        assertEquals("SENT 2026-12-13 12:34:56 [alice] ",
                msg.formatForLog("SENT"));
    }

}
