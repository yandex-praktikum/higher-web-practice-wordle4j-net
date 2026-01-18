package ru.yandex.practicum.exception;

public class UnlimitedException extends RuntimeException {
    public UnlimitedException() {
    }

    public UnlimitedException(String message) {
        super(message);
    }
}
