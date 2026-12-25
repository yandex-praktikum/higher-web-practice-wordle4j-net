package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Ошибка чтения или разбора файла словаря.
 */
public class DictionaryLoadException extends ResourceException {

    public DictionaryLoadException(String message) {
        super(message);
    }

    public DictionaryLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
