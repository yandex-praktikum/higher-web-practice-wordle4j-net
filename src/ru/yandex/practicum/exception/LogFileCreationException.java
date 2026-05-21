package ru.yandex.practicum.exception;

public class LogFileCreationException extends Exception {

    public LogFileCreationException(String message) {
        super(message);
    }

    public LogFileCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
