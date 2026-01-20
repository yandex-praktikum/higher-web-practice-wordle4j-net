package ru.yandex.practicum.exception;

// системные ошибки
public class SystemException extends WordleException {
    public SystemException(String message, Throwable cause) {
        super(message, cause);
    }
}
