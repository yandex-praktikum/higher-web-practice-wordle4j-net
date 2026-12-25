package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * База для проверяемых ошибок игровых ситуаций.
 */
public abstract class GameException extends WordleException {

    protected GameException(String message) {
        super(message);
    }

    protected GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
