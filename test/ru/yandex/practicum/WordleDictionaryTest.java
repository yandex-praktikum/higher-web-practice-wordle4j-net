package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.DictionaryEmptyException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {

    private WordleDictionary dictionary;

    @BeforeEach
    void setUp() throws DictionaryEmptyException {
        dictionary = new WordleDictionary(List.of("герой", "гонец", "книга", "мечта", "трава"));
    }

    @Test
    void normalizeReplacesYoAndLowercases() {
        assertEquals("елка", WordleDictionary.normalize("Ёлка"));
        assertEquals("поезд", WordleDictionary.normalize("  ПОЁЗД  "));
    }

    @Test
    void analyzeGuessMatchesSpecExample() {
        assertEquals("+^-^-", WordleDictionary.analyzeGuess("гонец", "герой"));
    }

    @Test
    void analyzeGuessExactMatch() {
        assertEquals("+++++", WordleDictionary.analyzeGuess("герой", "герой"));
    }

    @Test
    void analyzeGuessHandlesDuplicateLetters() {
        String hint = WordleDictionary.analyzeGuess("ааааа", "маама");
        assertEquals("-++-+", hint);
    }

    @Test
    void filterCandidatesRespectsHistory() {
        List<String> guesses = List.of("гонец");
        List<String> hints = List.of("+^-^-");
        List<String> candidates = dictionary.filterCandidates(guesses, hints);
        assertTrue(candidates.contains("герой"));
        assertFalse(candidates.contains("книга"));
    }

    @Test
    void retainMatchingCandidatesNarrowsSet() throws DictionaryEmptyException {
        WordleDictionary full = new WordleDictionary(List.of("герой", "гонец", "книга"));
        Set<String> candidates = full.getAllWordsSet();
        WordleDictionary.retainMatchingCandidates(candidates, "гонец", "+^-^-");
        assertEquals(1, candidates.size());
        assertTrue(candidates.contains("герой"));
    }

    @Test
    void pickHintWordDoesNotRepeatAndSkipsAnswer() throws DictionaryEmptyException {
        Set<String> candidates = dictionary.getAllWordsSet();
        String first = dictionary.pickHintWord(candidates, List.of(), List.of(), "герой");
        assertNotNull(first);
        assertNotEquals("герой", first);
        String second = dictionary.pickHintWord(candidates, List.of(first), List.of(), "герой");
        if (dictionary.getWords().size() > 2) {
            assertNotEquals(first, second);
        }
    }

    @Test
    void containsChecksNormalizedForm() {
        assertTrue(dictionary.contains("ГЕРОЙ"));
        assertFalse(dictionary.contains("дом"));
    }

    @Test
    void emptyDictionaryThrows() {
        assertThrows(DictionaryEmptyException.class,
                () -> new WordleDictionary(List.of()));
    }
}
