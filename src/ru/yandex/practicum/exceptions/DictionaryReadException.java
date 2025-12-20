package ru.yandex.practicum.exceptions;

public class DictionaryReadException extends RuntimeException {
    public DictionaryReadException(String message, Throwable cause) {
        super(message, cause);
    }

    public DictionaryReadException(String message) {
        super(message);
    }
}