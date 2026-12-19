package ru.netology.chatcommon;

import java.util.regex.Pattern;

/**Валидация имени пользователя и сообщений.*/
public final class Validation {

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[\\p{L}\\p{N}_\\-.]+$");

    private Validation() {
    }

    /**
     * Проверяет имя пользователя. Возвращает OK, если имя корректно,
     * иначе — код ошибки из протокола.
     */
    public static String validateUsername(String username) {
        if (username == null) {
            return Protocol.ERR_INVALID_USERNAME;
        }

        if (username.length() < Protocol.MIN_USERNAME_LENGTH
                || username.length() > Protocol.MAX_USERNAME_LENGTH) {
            return Protocol.ERR_INVALID_USERNAME;
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return Protocol.ERR_INVALID_USERNAME;
        }
        return Protocol.OK;
    }

    /**
     * Проверяет текст сообщения. Возвращает OK, если корректно,
     * иначе — код ошибки.
     *
     * @param text             текст сообщения (без перевода строки)
     * @param maxMessageLength максимальная допустимая длина
     */
    public static String validateMessage(String text, int maxMessageLength) {
        if (text == null || text.isBlank()) {
            return Protocol.ERR_BAD_REQUEST;
        }
        // сообщение не должно содержать перевод строки
        if (text.contains("\n") || text.contains("\r") ) {
            return Protocol.ERR_BAD_REQUEST;
        }
        if (text.length() > maxMessageLength) {
            return Protocol.ERR_MESSAGE_TOO_LONG;
        }
        return Protocol.OK;
    }
}
