package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Базовое проверяемое исключение приложения.
 */
public abstract class WordleException extends Exception {

    protected WordleException(String message) {
        super(message);
    }

    protected WordleException(String message, Throwable cause) {
        super(message, cause);
    }
}
