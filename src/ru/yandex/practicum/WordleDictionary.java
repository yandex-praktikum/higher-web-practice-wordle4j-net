package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Нормализованный игровой словарь и правила сравнения букв.
 */
public class WordleDictionary {

    public static final int WORD_LENGTH = 5;
    private static final Pattern RUSSIAN_WORD = Pattern.compile("[а-я]{5}");
    private final List<String> words;
    private final Set<String> wordSet;

    public WordleDictionary(List<String> sourceWords) {
        Objects.requireNonNull(sourceWords, "sourceWords");
        Set<String> uniqueWords = new LinkedHashSet<>();
        for (String sourceWord : sourceWords) {
            if (sourceWord == null) {
                continue;
            }
            String normalized = normalize(sourceWord);
            if (isPlayableWord(normalized)) {
                uniqueWords.add(normalized);
            }
        }
        if (uniqueWords.isEmpty()) {
            throw new IllegalArgumentException("Словарь не содержит подходящих слов из пяти букв");
        }
        this.words = Collections.unmodifiableList(new ArrayList<>(uniqueWords));
        this.wordSet = Collections.unmodifiableSet(new HashSet<>(uniqueWords));
    }

    public List<String> getWords() {
        return words;
    }

    public int size() {
        return words.size();
    }

    public boolean contains(String word) {
        return word != null && wordSet.contains(normalize(word));
    }

    public String getRandomWord(Random random) {
        Objects.requireNonNull(random, "random");
        return words.get(random.nextInt(words.size()));
    }

    /**
     * Приводит строку к игровому виду: обрезает пробелы по краям,
     * переводит в нижний регистр и заменяет «ё» на «е».
     */
    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    /**
     * Проверяет, что после нормализации слово состоит ровно из пяти русских букв.
     */
    public static boolean isValidWord(String rawWord) {
        return rawWord != null && RUSSIAN_WORD.matcher(normalize(rawWord)).matches();
    }

    private static boolean isPlayableWord(String normalizedWord) {
        return normalizedWord != null && RUSSIAN_WORD.matcher(normalizedWord).matches();
    }

    /**
     * Сравнивает попытку с загаданным словом по правилам Wordle.
     * Каждая буква загаданного слова может быть учтена только один раз.
     */
    public static String calculateFeedback(String guess, String answer) {
        if (guess == null || answer == null || !isValidWord(guess) || !isValidWord(answer)) {
            throw new IllegalArgumentException("Для проверки нужны два слова из пяти русских букв");
        }
        String normalizedGuess = normalize(guess);
        String normalizedAnswer = normalize(answer);
        char[] result = new char[WORD_LENGTH];
        Arrays.fill(result, '-');
        boolean[] usedAnswerLetters = new boolean[WORD_LENGTH];

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (normalizedGuess.charAt(i) == normalizedAnswer.charAt(i)) {
                result[i] = '+';
                usedAnswerLetters[i] = true;
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (result[i] == '+') {
                continue;
            }
            char guessLetter = normalizedGuess.charAt(i);
            for (int j = 0; j < WORD_LENGTH; j++) {
                if (!usedAnswerLetters[j] && normalizedAnswer.charAt(j) == guessLetter) {
                    result[i] = '^';
                    usedAnswerLetters[j] = true;
                    break;
                }
            }
        }
        return new String(result);
    }
}
