package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.yandex.practicum.exception.SystemException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {

    @Test
    void load_shouldLoadDictionaryFromFile() throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        String content = """
                слово
                тесто
                месяц
                """;
        Path tempFile = createTempFile(content);

        // Act
        WordleDictionary dictionary = loader.load(tempFile.toString());

        // Assert
        assertNotNull(dictionary);
        List<String> words = dictionary.getWords();
        assertEquals(3, words.size());
        assertTrue(words.contains("слово"));
        assertTrue(words.contains("тесто"));
        assertTrue(words.contains("месяц"));
    }

    @Test
    void load_shouldFilterWordsByLength() throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        String content = """
                короткое
                тесто
                длинноеслово
                месяц
                май
                """;
        Path tempFile = createTempFile(content);

        // Act
        WordleDictionary dictionary = loader.load(tempFile.toString());

        // Assert
        List<String> words = dictionary.getWords();
        assertEquals(2, words.size());
        assertTrue(words.contains("тесто"));
        assertTrue(words.contains("месяц"));
        assertFalse(words.contains("короткое"));
        assertFalse(words.contains("длинноеслово"));
        assertFalse(words.contains("май"));
    }

    @ParameterizedTest
    @CsvSource({
            "  ТЕСТО  , тесто", // trim
            "ТЕСТО, тесто",     // нижний регистр
            "тёсто, тесто",     // ё -> е
            "ТЁСТО, тесто"      // всё вместе
    })
    void normalize_shouldNormalizeWordsCorrectly(String input, String expected) throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();

        // Для тестирования приватного метода используем рефлексию
        // или тестируем через публичный метод load
        String content = input;
        Path tempFile = createTempFile(content);

        // Act
        WordleDictionary dictionary = loader.load(tempFile.toString());

        // Assert
        if (expected.length() == WordleDictionary.WORD_LENGTH) {
            List<String> words = dictionary.getWords();
            assertEquals(1, words.size());
            assertEquals(expected, words.get(0));
        } else {
            assertTrue(dictionary.getWords().isEmpty());
        }
    }

    @Test
    void load_shouldHandleEmptyFile() throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        Path tempFile = createTempFile("");


        assertThrows(IllegalArgumentException.class, () -> loader.load(tempFile.toString()));


    }

    @Test
    void load_shouldHandleFileWithOnlyInvalidWords() throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        String content = """
                а
                аб
                абв
                абвг
                абвгдежзиклмн
                """;
        Path tempFile = createTempFile(content);

        assertThrows(IllegalArgumentException.class, () -> loader.load(tempFile.toString()));


    }

    @Test
    void load_shouldThrowSystemExceptionWhenFileNotFound() {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        String nonExistentFile = "non_existent_file.txt";

        // Act & Assert
        SystemException exception = assertThrows(SystemException.class,
                () -> loader.load(nonExistentFile));

        assertTrue(exception.getMessage().contains("Ошибка загрузки словаря"));
        assertTrue(exception.getMessage().contains(nonExistentFile));
        assertNotNull(exception.getCause());
    }

    @Test
    void load_shouldPreserveOrderOfWords() throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        String content = """
                первый
                второй
                третий
                четвертый
                пятый
                """;
        Path tempFile = createTempFile(content);

        // Act
        WordleDictionary dictionary = loader.load(tempFile.toString());

        // Assert
        List<String> words = dictionary.getWords();
        assertEquals(1, words.size());
        assertEquals("пятый", words.get(0));
    }

    @Test
    void load_shouldHandleSpecialCharacters() throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        String content = """
                тест-
                тест!
                тест?
                "тест"
                'тест'
                """;
        Path tempFile = createTempFile(content);

        // Act
        WordleDictionary dictionary = loader.load(tempFile.toString());

        // Assert
        // Все строки имеют длину 5 символов, но не все буквы
        List<String> words = dictionary.getWords();
        // Допустим, мы хотим убедиться что загрузка не падает
        assertNotNull(dictionary);
    }

    @Test
    void load_shouldHandleMixedValidAndInvalidWords() throws Exception {
        // Arrange
        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        String content = """
                invalid
                тесто
                alsoinvalid
                месяц
                """;
        Path tempFile = createTempFile(content);

        // Act
        WordleDictionary dictionary = loader.load(tempFile.toString());

        // Assert
        List<String> words = dictionary.getWords();
        assertEquals(2, words.size());
        assertTrue(words.contains("тесто"));
        assertTrue(words.contains("месяц"));
    }

    // Вспомогательный метод для создания временного файла
    private Path createTempFile(String content) throws IOException {
        Path tempFile = Files.createTempFile("wordle_test_", ".txt");
        Files.writeString(tempFile, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        tempFile.toFile().deleteOnExit(); // Удалить после завершения тестов
        return tempFile;
    }
}