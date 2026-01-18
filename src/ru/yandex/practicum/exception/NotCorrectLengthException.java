package ru.yandex.practicum.exception;

public class NotCorrectLengthException extends RuntimeException {

    public NotCorrectLengthException() {
    }

    public NotCorrectLengthException(String message) {
        super(message);
    }
}
