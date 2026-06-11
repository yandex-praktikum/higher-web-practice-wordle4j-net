package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.WordleNotGameException;
import java.util.List;
import java.util.Random;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {

    private final List<String> words;
    private final Random random = new Random();

    public WordleDictionary(List<String> words) {
        this.words = words;
    }

    public List<String> getWords() {
        return words;
    }

    public boolean hasWord(String word) {
        if (word == null) {
            return false;
        }
         return words.contains(word);
    }

    public String getRandomWord() {
        if (words == null || words.isEmpty()) {
            throw new WordleNotGameException("Словарь пуст, невозможно выбрать слово");
        }
        int wordIndex = random.nextInt(words.size());
        return words.get(wordIndex);
    }
}
