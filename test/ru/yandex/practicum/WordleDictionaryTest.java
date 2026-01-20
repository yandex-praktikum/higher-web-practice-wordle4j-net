package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.yandex.practicum.exception.InvalidWordFormatException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {

    private WordleDictionary dictionary;
    private List<String> sampleWords;

    @BeforeEach
    void setUp() {
        sampleWords = Arrays.asList(
                "тесто", "месяц", "слово", "речка", "столб",
                "кость", "гость", "пять", "шесть", "семь"
        );
        dictionary = new WordleDictionary(sampleWords);
    }

    @Test
    @DisplayName("Конструктор должен выбросить IllegalArgumentException при null списке")
    void constructor_shouldThrowIllegalArgumentExceptionWhenNullList() {
        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> new WordleDictionary(null)
        );
        assertEquals("Словарь пуст или не инициализирован", exception.getMessage());
    }

    @Test
    @DisplayName("Конструктор должен выбросить IllegalArgumentException при пустом списке")
    void constructor_shouldThrowIllegalArgumentExceptionWhenEmptyList() {
        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> new WordleDictionary(Collections.emptyList())
        );
        assertEquals("Словарь пуст или не инициализирован", exception.getMessage());
    }

    @Test
    @DisplayName("Конструктор должен создать копию списка слов")
    void constructor_shouldCreateCopyOfWordList() {
        List<String> mutableList = new java.util.ArrayList<>(Arrays.asList("тесто", "месяц"));
        WordleDictionary dict = new WordleDictionary(mutableList);

        // Изменяем оригинальный список
        mutableList.add("новое");

        // Словарь не должен измениться
        assertEquals(2, dict.getWords().size());
        assertFalse(dict.contains("новое"));
    }

    @Test
    @DisplayName("getWords должен возвращать неизменяемый список")
    void getWords_shouldReturnUnmodifiableList() {
        List<String> words = dictionary.getWords();

        assertThrows(UnsupportedOperationException.class,
                () -> words.add("новое"));

        assertThrows(UnsupportedOperationException.class,
                () -> words.remove(0));
    }

    @Test
    @DisplayName("contains должен возвращать true для существующего слова")
    void contains_shouldReturnTrueForExistingWord() {
        assertTrue(dictionary.contains("тесто"));
        assertTrue(dictionary.contains("месяц"));
        assertTrue(dictionary.contains("слово"));
    }

    @Test
    @DisplayName("contains должен возвращать false для несуществующего слова")
    void contains_shouldReturnFalseForNonExistingWord() {
        assertFalse(dictionary.contains("абвгд"));
        assertFalse(dictionary.contains("тесто1"));
        assertFalse(dictionary.contains(""));
        assertFalse(dictionary.contains(null));
    }

    @Test
    @DisplayName("contains должен быть регистрозависимым")
    void contains_shouldBeCaseSensitive() {
        assertFalse(dictionary.contains("Тесто"));
        assertFalse(dictionary.contains("ТЕСТО"));
        assertFalse(dictionary.contains("тЕсТо"));
    }

    @Test
    @DisplayName("validateWord должен пропускать корректное слово")
    void validateWord_shouldAcceptValidWord() {
        assertDoesNotThrow(() -> dictionary.validateWord("тесто"));
        assertDoesNotThrow(() -> dictionary.validateWord("месяц"));
        assertDoesNotThrow(() -> dictionary.validateWord("слово"));
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для null")
    void validateWord_shouldThrowInvalidWordFormatExceptionForNull() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord(null)
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для пустой строки")
    void validateWord_shouldThrowInvalidWordFormatExceptionForEmptyString() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для строки с пробелами")
    void validateWord_shouldThrowInvalidWordFormatExceptionForBlankString() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("   ")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для слишком короткого слова")
    void validateWord_shouldThrowInvalidWordFormatExceptionForShortWord() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("тест")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для слишком длинного слова")
    void validateWord_shouldThrowInvalidWordFormatExceptionForLongWord() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("тестоо")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для слова с цифрами")
    void validateWord_shouldThrowInvalidWordFormatExceptionForWordWithDigits() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("тест1")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для слова со знаками препинания")
    void validateWord_shouldThrowInvalidWordFormatExceptionForWordWithPunctuation() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("тест!")
        );
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("тест?")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать InvalidWordFormatException для слова с пробелами")
    void validateWord_shouldThrowInvalidWordFormatExceptionForWordWithSpaces() {
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord(" тесто")
        );
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("тесто ")
        );
        assertThrows(
                InvalidWordFormatException.class,
                () -> dictionary.validateWord("тес то")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать WordNotFoundInDictionaryException для слова не из словаря")
    void validateWord_shouldThrowWordNotFoundInDictionaryExceptionForWordNotInDictionary() {
        assertThrows(
                WordNotFoundInDictionaryException.class,
                () -> dictionary.validateWord("абвгд")
        );
    }

    @Test
    @DisplayName("validateWord должен выбрасывать правильный тип исключения в правильном порядке")
    void validateWord_shouldThrowCorrectExceptionInCorrectOrder() {
        // Сначала проверка формата, потом наличие в словаре
        // Короткое слово - InvalidWordFormatException
        assertThrows(InvalidWordFormatException.class,
                () -> dictionary.validateWord("тест"));

        // Слово с цифрой - InvalidWordFormatException
        assertThrows(InvalidWordFormatException.class,
                () -> dictionary.validateWord("тест1"));

        // Корректный формат, но нет в словаре - WordNotFoundInDictionaryException
        assertThrows(WordNotFoundInDictionaryException.class,
                () -> dictionary.validateWord("абвгд"));
    }

    @ParameterizedTest
    @CsvSource({
            // Полное совпадение
            "тесто, тесто, +++++",

            // Буквы есть, но позиции разные
            "тсеот, тесто, +^^^^",

            // Частичное совпадение
            "ттттт, тесто, +--+-",
            "ооооо, тесто, ----+",

            // Ничего не совпадает
            "абвгд, тесто, -----",

            // Сложный случай с повторяющимися буквами
            "гость, кость, -++++",
            "кость, гость, -++++",
    })
    @DisplayName("analyze должен корректно анализировать совпадения")
    void analyze_shouldCorrectlyAnalyzeMatches(String guess, String answer, String expected) {
        String result = WordleDictionary.analyze(guess, answer);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("analyze должен корректно обрабатывать повторяющиеся буквы")
    void analyze_shouldHandleDuplicateLettersCorrectly() {
        // Буква 'т' есть в ответе два раза
        assertEquals("+--+-", WordleDictionary.analyze("ттттт", "тесто"));

        // Буква 'о' есть в ответе на другой позиции
        assertEquals("----+", WordleDictionary.analyze("ооооо", "тесто"));
    }

    @Test
    @DisplayName("analyze должен быть чувствителен к регистру")
    void analyze_shouldBeCaseSensitive() {
        assertEquals("-----", WordleDictionary.analyze("ТЕСТО", "тесто"));
        assertEquals("-+-+-", WordleDictionary.analyze("ТеСтО", "тесто"));
    }

    @Test
    @DisplayName("analyze должен возвращать строку длиной 5")
    void analyze_shouldReturnStringOfLengthFive() {
        String result = WordleDictionary.analyze("тесто", "тесто");
        assertEquals(5, result.length());

        result = WordleDictionary.analyze("абвгд", "тесто");
        assertEquals(5, result.length());
    }

    @Test
    @DisplayName("analyze должен правильно обрабатывать все буквы на разных позициях")
    void analyze_shouldCorrectlyHandleAllLettersOnDifferentPositions() {
        assertEquals("^^^^^", WordleDictionary.analyze("остет", "тесто"));
    }

    @Test
    @DisplayName("WORD_LENGTH должна быть равна 5")
    void wordLength_shouldBeFive() {
        assertEquals(5, WordleDictionary.WORD_LENGTH);
    }

    @Test
    @DisplayName("Словарь должен сохранять порядок слов")
    void dictionary_shouldPreserveWordOrder() {
        List<String> orderedWords = Arrays.asList("первый", "второй", "третий", "четвертый", "пятый");
        WordleDictionary orderedDict = new WordleDictionary(orderedWords);

        List<String> retrievedWords = orderedDict.getWords();
        assertEquals(orderedWords.size(), retrievedWords.size());
        for (int i = 0; i < orderedWords.size(); i++) {
            assertEquals(orderedWords.get(i), retrievedWords.get(i));
        }
    }

    @Test
    @DisplayName("Словарь должен содержать все добавленные слова")
    void dictionary_shouldContainAllAddedWords() {
        for (String word : sampleWords) {
            assertTrue(dictionary.contains(word), "Словарь должен содержать слово: " + word);
        }
    }

    @Test
    @DisplayName("Словарь не должен принимать слова разной длины")
    void dictionary_shouldNotAcceptWordsOfDifferentLengths() {
        // Это проверяется в конструкторе WordleDictionaryLoader,
        // но здесь мы проверяем, что словарь работает только со словами длины 5
        List<String> wordsWithDifferentLengths = Arrays.asList("слово", "длинноеслово", "кот");
        // Это должно быть обработано на уровне загрузки словаря
        // Словарь сам по себе может содержать любые строки, но validateWord проверит длину
        WordleDictionary dict = new WordleDictionary(wordsWithDifferentLengths);

        // validateWord должен отвергнуть слова неправильной длины
        assertThrows(InvalidWordFormatException.class, () -> dict.validateWord("длинноеслово"));
        assertThrows(InvalidWordFormatException.class, () -> dict.validateWord("кот"));
    }
}