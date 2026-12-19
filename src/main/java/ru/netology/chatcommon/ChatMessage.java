package ru.netology.chatcommon;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class ChatMessage {
    private static final DateTimeFormatter FORMATTER = Protocol.TIME_FORMATTER;

    private final String username;
    private final String text;
    private final LocalDateTime timestamp;

    public ChatMessage(String username, String text, LocalDateTime timestamp) {
        this.username = Objects.requireNonNull(username, "username");
        this.text = Objects.requireNonNull(text, "text");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public ChatMessage(String username, String text) {
        this(username, text, LocalDateTime.now());
    }

    public String getUsername() {
        return username;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }


    // Формат строки для рассылки
    // 2026-12-13 12:34:56 [Alice] Привет
    public String formatForBroadcast() {
        return FORMATTER.format(timestamp) + " [" + username + "] " + text;
    }


    // Формат строки для записи в лог:
    // SENT 2026-12-13 12:34:56 [alice] Привет
    public String formatForLog(String direction) {
        return direction + " " + FORMATTER.format(timestamp) + " [" + username + "] " + text;
    }

    @Override
    public String toString() {
        return formatForBroadcast();
    }

}
