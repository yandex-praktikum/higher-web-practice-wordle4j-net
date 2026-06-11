package ru.yandex.practicum.exceptions;

public class WordleNotGameException extends RuntimeException {
    public WordleNotGameException(String message) {
        super(message);
    }
}
