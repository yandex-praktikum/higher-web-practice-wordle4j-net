package ru.yandex.practicum.exception;

public class InvalidWordFormatException extends GameException {
    public InvalidWordFormatException(String word) {
        super("Некорректный формат слова: " + word);
    }
}
