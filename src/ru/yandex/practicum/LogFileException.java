package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Не удалось открыть лог-файл для записи.
 */
public class LogFileException extends ResourceException {

    public LogFileException(String message) {
        super(message);
    }

    public LogFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
