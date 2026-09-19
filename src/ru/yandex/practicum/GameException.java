package ru.yandex.practicum;

public abstract class GameException extends Exception {
    public GameException(String message) {
        super(message);
    }
}