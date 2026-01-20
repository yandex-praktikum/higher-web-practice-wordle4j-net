package ru.yandex.practicum;

import ru.yandex.practicum.exception.GameException;
import ru.yandex.practicum.exception.InvalidWordFormatException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WordleGame {

    public static final int MAX_STEPS = 6;

    private final WordleDictionary dictionary;
    private final String answer;
    private final List<String> guesses = new ArrayList<>();
    private final List<String> hints = new ArrayList<>();
    private int stepsLeft;
    private boolean hintWasUsed = false;

    public WordleGame(WordleDictionary dictionary) {
        this.dictionary = dictionary;
        this.answer = chooseRandomAnswer(dictionary);
        this.stepsLeft = MAX_STEPS;
    }

    // для тестов
    WordleGame(WordleDictionary dictionary, String answer) {
        this.dictionary = dictionary;
        this.answer = answer;
        this.stepsLeft = MAX_STEPS;
    }

    private static String chooseRandomAnswer(WordleDictionary dictionary) {
        List<String> words = dictionary.getWords();
        return words.get(new Random().nextInt(words.size()));
    }

    /**
     * Делает игровой ход.
     * Возвращает строку-подсказку.
     */
    public String makeMove(String word)
            throws InvalidWordFormatException, WordNotFoundInDictionaryException {

        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена");
        }

        dictionary.validateWord(word);

        String hint = WordleDictionary.analyze(word, answer);

        guesses.add(word);
        hints.add(hint);
        stepsLeft--;

        return hint;
    }

    /**
     * Подсказка компьютера — подходящее слово из словаря
     */
    public String getHintWord() throws GameException {
        hintWasUsed = true;

        List<String> candidates = getPossibleWords();
        if (candidates.isEmpty()) {
            throw new GameException("Подходящих слов не осталось — ошибка логики игры");
        }

        return candidates.get(0); // можно рандомизировать, но детерминизм удобен для тестов
    }

    /**
     * Фильтрация словаря по истории ходов
     */
    public List<String> getPossibleWords() {
        List<String> candidates = new ArrayList<>();

        outer:
        for (String candidate : dictionary.getWords()) {
            for (int i = 0; i < guesses.size(); i++) {
                String expectedHint = hints.get(i);
                String actualHint = WordleDictionary.analyze(guesses.get(i), candidate);

                if (!expectedHint.equals(actualHint)) {
                    continue outer;
                }
            }
            candidates.add(candidate);
        }

        return candidates;
    }

    public boolean isWin() {
        if (guesses.isEmpty()) {
            return false;
        }
        return guesses.get(guesses.size() - 1).equals(answer);
    }

    public boolean isFinished() {
        return isWin() || stepsLeft <= 0;
    }

    public int getStepsLeft() {
        return stepsLeft;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean wasHintUsed() {
        return hintWasUsed;
    }

    public List<String> getGuesses() {
        return List.copyOf(guesses);
    }

    // ---------------------

    public List<String> getHints() {
        return List.copyOf(hints);
    }
}
