package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleDictionaryTest {

    @Test
    void normalizeHandlesCaseSpacesAndYo() {
        assertEquals("ежики", WordleDictionary.normalize("  ЁЖИКИ  "));
        assertEquals("герой", WordleDictionary.normalize("Герой"));
        assertEquals("", WordleDictionary.normalize(null));
    }

    @Test
    void isValidWordAcceptsOnlyFiveCyrillicLettersAfterNormalization() {
        assertTrue(WordleDictionary.isValidWord("герой"));
        assertTrue(WordleDictionary.isValidWord("  ЁЖИКИ "));
        assertFalse(WordleDictionary.isValidWord("кот"));
        assertFalse(WordleDictionary.isValidWord("hello"));
        assertFalse(WordleDictionary.isValidWord("слoво"));
        assertFalse(WordleDictionary.isValidWord("12345"));
        assertFalse(WordleDictionary.isValidWord("дом-лад"));
        assertFalse(WordleDictionary.isValidWord(null));
    }

    @Test
    void constructorFiltersNormalizesAndDeduplicatesWords() {
        List<String> sourceWords = Arrays.asList(
                "АРБУЗ", "ёжики", "кот", "дом-лад", "арбуз", "   СЛОВО  ", "hello", null
        );
        WordleDictionary dictionary = new WordleDictionary(sourceWords);

        assertEquals(List.of("арбуз", "ежики", "слово"), dictionary.getWords());
        assertEquals(3, dictionary.size());
        assertTrue(dictionary.contains("ЁЖИКИ"));
        assertTrue(dictionary.contains("  Арбуз  "));
        assertFalse(dictionary.contains("кот"));
        assertFalse(dictionary.contains(null));
    }

    @Test
    void constructorRejectsDictionaryWithoutPlayableWords() {
        assertThrows(IllegalArgumentException.class,
                () -> new WordleDictionary(List.of("кот", "дом-лад", "hello", " ")));
    }

    @Test
    void wordsCollectionIsUnmodifiable() {
        WordleDictionary dictionary = new WordleDictionary(List.of("герой", "слово"));
        assertThrows(UnsupportedOperationException.class, () -> dictionary.getWords().add("арбуз"));
    }

    @Test
    void randomWordAlwaysBelongsToDictionary() {
        List<String> source = List.of("арбуз", "герой", "слово", "тесто");
        WordleDictionary dictionary = new WordleDictionary(source);
        Random random = new Random(42);
        for (int i = 0; i < 20; i++) {
            assertTrue(dictionary.contains(dictionary.getRandomWord(random)));
        }
    }

    @Test
    void calculateFeedbackMirrorsAssignmentExample() {
        assertEquals("+^-^-", WordleDictionary.calculateFeedback("гонец", "герой"));
    }

    @Test
    void calculateFeedbackHandlesExactAbsentAndDuplicateLetters() {
        assertEquals("+++++", WordleDictionary.calculateFeedback("герой", "герой"));
        assertEquals("-^---", WordleDictionary.calculateFeedback("арбуз", "герой"));
        assertEquals("+----", WordleDictionary.calculateFeedback("ааааа", "абвгд"));
        assertEquals("++---", WordleDictionary.calculateFeedback("ааааа", "аабвб"));
        assertEquals("-++++", WordleDictionary.calculateFeedback("ааааа", "баааа"));
        assertEquals("++++-", WordleDictionary.calculateFeedback("ааааб", "ааааа"));
        assertEquals("+++++", WordleDictionary.calculateFeedback("ЁЖИКИ", "ежики"));
    }

    @Test
    void calculateFeedbackRejectsInvalidWords() {
        assertThrows(IllegalArgumentException.class, () -> WordleDictionary.calculateFeedback(null, "герой"));
        assertThrows(IllegalArgumentException.class, () -> WordleDictionary.calculateFeedback("кот", "герой"));
        assertThrows(IllegalArgumentException.class, () -> WordleDictionary.calculateFeedback("слoво", "герой"));
        assertThrows(IllegalArgumentException.class, () -> WordleDictionary.calculateFeedback("герой", "12345"));
    }
}
