package ru.yandex.practicum.exception;

public class WordNotFoundException extends RuntimeException {

    public WordNotFoundException() {
    }

    public WordNotFoundException(String message) {
        super(message);
    }
}
