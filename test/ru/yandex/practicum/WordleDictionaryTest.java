package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {

    @Test
    void normalizeLowersCaseAndReplacesYo() {
        assertEquals("ежик", WordleDictionary.normalize("ЁЖИК"));
        assertEquals("слово", WordleDictionary.normalize("Слово"));
    }

    @Test
    void compareWordsMarksExactMatch() {
        assertEquals("+++++", WordleDictionary.compareWords("герой", "герой"));
    }

    @Test
    void compareWordsMatchesTaskExample() {
        // пример из ТЗ: загадано "герой", введено "гонец" -> "+^-^-"
        assertEquals("+^-^-", WordleDictionary.compareWords("герой", "гонец"));
    }

    @Test
    void compareWordsDoesNotOvercreditDuplicateLetters() {
        // в guess три буквы "о", в answer только две — лишняя не должна стать "^"
        assertEquals("--+^+", WordleDictionary.compareWords("слово", "около"));
    }

    @Test
    void containsFindsWord() {
        WordleDictionary dictionary = new WordleDictionary(List.of("герой", "слово"));
        assertTrue(dictionary.contains("герой"));
        assertFalse(dictionary.contains("книга"));
    }
}