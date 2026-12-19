package ru.netology.chatcommon;

public class ChatMessageFormatException extends Exception {
    public ChatMessageFormatException(String message) {
        super(message);
    }

    public ChatMessageFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
