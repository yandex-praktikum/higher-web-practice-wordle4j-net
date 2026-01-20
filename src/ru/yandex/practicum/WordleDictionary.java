package ru.yandex.practicum;

import ru.yandex.practicum.exception.InvalidWordFormatException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WordleDictionary {
    public static final int WORD_LENGTH = 5;
    private final List<String> words;

    public WordleDictionary(List<String> words) {
        if (words == null || words.isEmpty()) {
            throw new IllegalArgumentException("Словарь пуст или не инициализирован");
        }
        this.words = new ArrayList<>(words);
    }

    /**
     * Алгоритм Wordle:
     * '+' — буква совпала и позиция совпала
     * '^' — буква есть, но позиция другая
     * '-' — буквы нет
     */
    public static String analyze(String guess, String answer) {
        char[] result = new char[WORD_LENGTH];
        boolean[] used = new boolean[WORD_LENGTH];

        // 1-й проход: точные совпадения
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                result[i] = '+';
                used[i] = true;
            } else {
                result[i] = '-';
            }
        }

        // 2-й проход: буквы не на своих местах
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (result[i] == '+') {
                continue;
            }

            char g = guess.charAt(i);
            for (int j = 0; j < WORD_LENGTH; j++) {
                if (!used[j] && g == answer.charAt(j)) {
                    result[i] = '^';
                    used[j] = true;
                    break;
                }
            }
        }

        return new String(result);
    }

    public boolean contains(String word) {
        return words.contains(word);
    }

    public List<String> getWords() {
        return Collections.unmodifiableList(words);
    }

    /**
     * Проверяет корректность слова:
     * - не пустое
     * - длина 5
     * - только русские буквы
     * - есть в словаре
     */
    public void validateWord(String word)
            throws InvalidWordFormatException, WordNotFoundInDictionaryException {

        if (word == null || word.isBlank()) {
            throw new InvalidWordFormatException(word);
        }

        if (word.length() != WORD_LENGTH) {
            throw new InvalidWordFormatException(word);
        }

        for (char c : word.toCharArray()) {
            if (!Character.isLetter(c)) {
                throw new InvalidWordFormatException(word);
            }
        }

        if (!contains(word)) {
            throw new WordNotFoundInDictionaryException(word);
        }
    }

}
