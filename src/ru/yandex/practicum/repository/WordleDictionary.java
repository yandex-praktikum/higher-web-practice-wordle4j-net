package ru.yandex.practicum.repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class WordleDictionary {
    private final List<String> words;
    private final Set<String> wordsSet;
    private final Random random;

    public WordleDictionary() {
        this.words = new ArrayList<>();
        this.wordsSet = new HashSet<>();
        this.random = new Random();
    }

    public void addWord(String rawWord) {
        if (rawWord == null) {
            return;
        }

        String cleanWord = rawWord.trim().toLowerCase().replace('ё', 'е');

        if (cleanWord.length() == 5) {
            if (!wordsSet.contains(cleanWord)) {
                words.add(cleanWord);
                wordsSet.add(cleanWord);
            }
        }
    }

    public String getRandomWord() {
        if (words.isEmpty()) {
            throw new IllegalStateException("Словарь пуст. Невозможно начать игру");
        }
        return words.get(random.nextInt(words.size()));
    }

    public boolean contains(String word) {
        return wordsSet.contains(word);
    }

    public List<String> getFullList() {
        return new ArrayList<>(words);
    }

    public int getSize() {
        return words.size();
    }
}