package ru.netology.chatcommon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class SettingsLoader {
    private static final Logger log = LoggerFactory.getLogger(SettingsLoader.class);

    private static final String DEFAULT_FILE_NAME = "settings.txt";
    private static String fileName;

    public SettingsLoader() {
        this(DEFAULT_FILE_NAME);
    }

    public SettingsLoader(String fileName) {
        SettingsLoader.fileName = fileName;
    }


    // Загружает настройки из файла fileName
    public Map<String, String> load() throws IOException {

        Path path = Path.of(fileName);
        if (Files.isRegularFile(path)) {
            log.info("Чтение настроек из файла: {}", path.toAbsolutePath());
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                return parse(reader, fileName);
            } catch (IOException e) {
                throw new IOException("Не удалось прочитать файл настроек: " + path.toAbsolutePath(), e);
            }
        } else {
            throw new IOException("Не удалось прочитать файл настроек: " + path.toAbsolutePath());
        }
    }

    // Разбирает файл настроек
    private Map<String, String> parse(Reader reader, String source) throws IOException {
        Properties props = new Properties();
        props.load(reader);

        Map<String, String> result = new LinkedHashMap<>();
        for (String name : props.stringPropertyNames()) {
            String value = props.getProperty(name);
            if (value == null) {
                continue;
            }
            value = value.trim();
            if (value.isEmpty()) {
                continue;
            }
            result.put(name.trim(), value);
        }

        log.debug("Настройки загружены из {}: {} записей", source, result.size());
        return Collections.unmodifiableMap(result);
    }
}
