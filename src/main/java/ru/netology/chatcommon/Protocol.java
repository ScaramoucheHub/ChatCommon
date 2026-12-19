package ru.netology.chatcommon;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Константы и правила формирования сообщений чата.
 */
public final class Protocol {

    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final String CHARSET = "UTF-8";
    public static final int MESSAGE_MAX_SIZE = 1024*4;

    // формат первого сообщения клиента серверу (представление)
    // 2026-12-13 12:34:56 [Alice] NAME: имя
    // формат обычного сообщения в чате
    // 2026-12-13 12:34:56 [Alice] Привет
    // формат сообщения об ошибке
    // 2026-12-13 12:34:56 [Server] err_username_taken

    public static ChatMessage parseMessage(String str) throws ChatMessageFormatException {
        if (str == null)
            throw new IllegalArgumentException();

        int idxOpen = str.indexOf('[');
        int idxClose = str.indexOf(']');
        if (idxClose < idxOpen)
            throw new ChatMessageFormatException(ERR_BAD_REQUEST);

        String strTime = str.substring(0, idxOpen).trim();
        String name = str.substring(idxOpen + 1, idxClose);
        String text = str.substring(idxClose + 1).trim();

        LocalDateTime timestamp = null;
        try {
            timestamp = LocalDateTime.parse(strTime, TIME_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new ChatMessageFormatException(ERR_INVALID_TIMEFORMAT);
        }

        String nameValidation = Validation.validateUsername(name);
        if (!Protocol.OK.equals(nameValidation)) {
            throw new ChatMessageFormatException(ERR_INVALID_USERNAME);
        }
        return new ChatMessage(name, text, timestamp);
    }

    public static String parseName(String text) {
        if (text == null)
            throw new IllegalArgumentException();
        int idx = text.indexOf(':');
        return text.substring(idx+1).trim();
    }

    public static final String NAME = "NAME:";
    public static final String OK = "OK";
    public static final String SENT = "SENT";
    public static final String RECEIVED = "RECEIVED";

    private Protocol() {
    }

    // Префикс ответа сервера с ошибкой
    public static final String ERR_PREFIX = "err_";
    public static final String ERR_INVALID_TIMEFORMAT = "err_invalid_timeformat";
    public static final String ERR_INVALID_USERNAME = "err_invalid_username";
    //имя уже занято
    public static final String ERR_USERNAME_TAKEN = "err_username_taken";
    //сообщение слишком длинное
    public static final String ERR_MESSAGE_TOO_LONG = "err_message_too_long";
    //некорректный запрос
    public static final String ERR_BAD_REQUEST = "err_bad_request";
    //сервер перегружен
    public static final String ERR_SERVER_BUSY = "err_server_busy";
    //максимальная длина имени пользователя
    public static final int MAX_USERNAME_LENGTH = 32;
    // минимальная длина имени пользователя
    public static final int MIN_USERNAME_LENGTH = 2;
    //Проверяет, является ли строка ответом об ошибке
    /** Команда выхода из чата. */
    public static final String EXIT_COMMAND = "/exit";

    // Проверяет, является ли строка ответом об ошибке.
    public static boolean isError(String line) {
        return line != null && line.startsWith(ERR_PREFIX);
    }

}
