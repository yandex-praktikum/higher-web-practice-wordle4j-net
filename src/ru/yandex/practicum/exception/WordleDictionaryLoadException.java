package ru.yandex.practicum.exception;

public class WordleDictionaryLoadException extends RuntimeException {
    public WordleDictionaryLoadException() {
    }

    public WordleDictionaryLoadException(String message) {
        super(message);
    }

    public WordleDictionaryLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
