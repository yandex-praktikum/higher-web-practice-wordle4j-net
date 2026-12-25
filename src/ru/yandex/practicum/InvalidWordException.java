package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Введённое значение не является словом из пяти русских букв.
 */
public class InvalidWordException extends GameException {

    public InvalidWordException(String message) {
        super(message);
    }
}
