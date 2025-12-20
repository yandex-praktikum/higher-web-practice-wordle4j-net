package ru.yandex.practicum.repository;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {
    @Test
    void addWord_normalizesAndFiltersCorrectly() {
        WordleDictionary dict = new WordleDictionary();

        dict.addWord("  Тестт  ");
        dict.addWord("Ёлка");
        dict.addWord("дом");
        dict.addWord("пятьь");
        dict.addWord("длинноеслово");

        assertEquals(2, dict.getSize());
        assertTrue(dict.contains("тестт"));
        assertFalse(dict.contains("дом"));
    }

    @Test
    void getRandomWord_throwsWhenEmpty() {
        WordleDictionary dict = new WordleDictionary();
        assertThrows(IllegalStateException.class, dict::getRandomWord);
    }

    @Test
    void contains_isCaseInsensitive() {
        WordleDictionary dict = new WordleDictionary();
        dict.addWord("Тестт");

        assertTrue(dict.contains("тестт"));
        assertFalse(dict.contains("Тестт"));
    }
}