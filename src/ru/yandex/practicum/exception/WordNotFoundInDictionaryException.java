package ru.yandex.practicum.exception;

public class WordNotFoundInDictionaryException extends GameException {
    public WordNotFoundInDictionaryException(String word) {
        super("Слово отсутствует в словаре: " + word);
    }
}
