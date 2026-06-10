package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class WordleDictionary {
    public static final int DEFAULT_WORD_LENGTH = 5;
    private static final String RUSSIAN_WORD_PATTERN = "[а-яё]+";

    private final List<String> words;
    private final Set<String> wordSet;
    private final Random random;

    public WordleDictionary(List<String> rawWords) {
        this(rawWords, DEFAULT_WORD_LENGTH, new Random());
    }

    public WordleDictionary(List<String> rawWords, int wordLength) {
        this(rawWords, wordLength, new Random());
    }

    public WordleDictionary(List<String> rawWords, int wordLength, Random random) {
        LinkedHashSet<String> preparedWords = new LinkedHashSet<String>();
        for (String rawWord : rawWords) {
            String normalized = normalize(rawWord);
            if (isRussianWord(normalized) && normalized.length() == wordLength) {
                preparedWords.add(normalized);
            }
        }
        if (preparedWords.isEmpty()) {
            throw new EmptyDictionaryException("В словаре нет слов подходящей длины.");
        }
        this.words = Collections.unmodifiableList(new ArrayList<String>(preparedWords));
        this.wordSet = Collections.unmodifiableSet(new HashSet<String>(preparedWords));
        this.random = random;
    }

    public static String normalize(String word) {
        if (word == null) {
            return "";
        }
        return word.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    public static boolean isRussianWord(String word) {
        return word != null && word.matches(RUSSIAN_WORD_PATTERN);
    }

    public boolean contains(String word) {
        return wordSet.contains(normalize(word));
    }

    public String randomWord() {
        return words.get(random.nextInt(words.size()));
    }

    public List<String> getWords() {
        return words;
    }

    public int size() {
        return words.size();
    }
}
