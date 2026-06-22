package ru.yandex.practicum.game;

import lombok.Value;

import java.util.Random;
import java.util.Set;

@Value
public class WordleDictionary {
    Set<String> words;
    Random random = new Random();

    public boolean contains(String word) {
        return words.contains(word);
    }

    public String getRandomWord() {
        return words.stream().toList().get(random.nextInt(words.size()));
    }
}
