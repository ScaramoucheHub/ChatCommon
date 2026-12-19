import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.netology.chatcommon.SettingsLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SettingsLoaderTests {
    @TempDir
    Path tempDir;

    // создаёт файл с указанным содержимым в tempDir
    private Path writeSettings(String name, String content) throws IOException {
        Path file = tempDir.resolve(name);
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    //  Успешные сценарии

    @Test
    @DisplayName("Читает стандартный settings.txt с host, port, log")
    void loadDefaultSettingsTest() throws IOException {
        Path dir = tempDir;
        Path settings = dir.resolve("settings.txt");
        Files.writeString(settings,
                "host=127.0.0.1\nport=5555\nlog=file.log\n",
                StandardCharsets.UTF_8);

        SettingsLoader loader = new SettingsLoader(settings.toString());
        Map<String, String> settingsMap = loader.load();

        assertEquals(3, settingsMap.size());
        assertEquals("127.0.0.1", settingsMap.get("host"));
        assertEquals("5555", settingsMap.get("port"));
        assertEquals("file.log", settingsMap.get("log"));
    }

    @Test
    @DisplayName("Загружает файл с абсолютным путём")
    void loadAbsolutePathTest() throws IOException {
        Path file = writeSettings("custom.txt", "host=localhost\nport=8080\n");
        SettingsLoader loader = new SettingsLoader(file.toAbsolutePath().toString());

        Map<String, String> settingsMap = loader.load();

        assertEquals("localhost", settingsMap.get("host"));
        assertEquals("8080", settingsMap.get("port"));
    }

    @Test
    @DisplayName("Игнорирует пробелы вокруг ключей и значений")
    void trimsKeysAndValuesTest() throws IOException {
        Path file = writeSettings("spaces.txt",
                "  host  =  127.0.0.1  \nport=  5555\n");
        SettingsLoader loader = new SettingsLoader(file.toString());

        Map<String, String> settingsMap = loader.load();

        assertEquals("127.0.0.1", settingsMap.get("host"));
        assertEquals("5555", settingsMap.get("port"));
    }

    @Test
    @DisplayName("Игнорирует пустые значения")
    void skipsEmptyValuesTest() throws IOException {
        Path file = writeSettings("empty.txt",
                "host=127.0.0.1\nempty=\nport=5555\n");
        SettingsLoader loader = new SettingsLoader(file.toString());

        Map<String, String> settingsMap = loader.load();

        assertEquals(2, settingsMap.size());
        assertFalse(settingsMap.containsKey("empty"));
        assertEquals("127.0.0.1", settingsMap.get("host"));
        assertEquals("5555", settingsMap.get("port"));
    }

    @Test
    @DisplayName("Игнорирует пустые строки и строки из одних пробелов")
    void skipsWhitespaceOnlyLinesTest() throws IOException {
        Path file = writeSettings("whitespace.txt",
                "host=127.0.0.1\n\n   \nport=5555\n");
        SettingsLoader loader = new SettingsLoader(file.toString());

        Map<String, String> settingsMap = loader.load();

        assertEquals(2, settingsMap.size());
    }

    @Test
    @DisplayName("Игнорирует комментарии, начинающиеся с # или !")
    void ignoresCommentsTest() throws IOException {
        Path file = writeSettings("comments.txt",
                "# комментарий\n! ещё комментарий\nhost=127.0.0.1\nport=5555\n");
        SettingsLoader loader = new SettingsLoader(file.toString());

        Map<String, String> settingsMap = loader.load();

        assertEquals(2, settingsMap.size());
        assertEquals("127.0.0.1", settingsMap.get("host"));
        assertEquals("5555", settingsMap.get("port"));
    }


    // Ошибочные сценарии

    @Test
    @DisplayName("Файл не существует → IOException")
    void fileNotFoundTest() {
        SettingsLoader loader = new SettingsLoader(
                tempDir.resolve("missing.txt").toString());

        IOException ex = assertThrows(IOException.class, loader::load);
        assertTrue(ex.getMessage().contains("Не удалось прочитать файл настроек"));
    }

    @Test
    @DisplayName("Путь указывает на директорию → IOException")
    void pathIsDirectoryTest() {
        SettingsLoader loader = new SettingsLoader(tempDir.toString());

        assertThrows(IOException.class, loader::load);
    }

}
