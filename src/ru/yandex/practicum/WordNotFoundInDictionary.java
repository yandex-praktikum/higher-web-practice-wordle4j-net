package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Слово имеет корректный формат, но отсутствует в игровом словаре.
 */
public class WordNotFoundInDictionary extends GameException {

    public WordNotFoundInDictionary(String message) {
        super(message);
    }
}
