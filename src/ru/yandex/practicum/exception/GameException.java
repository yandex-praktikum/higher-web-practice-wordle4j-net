package ru.yandex.practicum.exception;

// игровые ошибки
public class GameException extends WordleException {
    public GameException(String message) {
        super(message);
    }
}
