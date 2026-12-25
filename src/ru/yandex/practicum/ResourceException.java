package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * База для ошибок работы программы с файлами и хранилищем.
 */
public abstract class ResourceException extends WordleException {

    protected ResourceException(String message) {
        super(message);
    }

    protected ResourceException(String message, Throwable cause) {
        super(message, cause);
    }
}
