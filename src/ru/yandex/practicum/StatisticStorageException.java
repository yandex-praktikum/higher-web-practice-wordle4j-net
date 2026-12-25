package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Ошибка загрузки или сохранения статистики игроков.
 */
public class StatisticStorageException extends ResourceException {

    public StatisticStorageException(String message) {
        super(message);
    }

    public StatisticStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
