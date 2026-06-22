package ru.yandex.practicum.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.exceptions.DictionaryLoadException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class WordleDictionaryLoaderTest {
    @TempDir
    Path tempDir;

    @Test
    void testNormalize() {
        assertEquals("ежик", WordleDictionaryLoader.normalize("Ёжик"));
        assertEquals("елка", WordleDictionaryLoader.normalize("ЁЛКА  "));
        assertEquals("привет", WordleDictionaryLoader.normalize("Привет"));
    }

    @Test
    void testLoadDictionaryWithCorrectInput() throws IOException {
        Path file = tempDir.resolve("words.txt");
        String content = """
                абазия
                абак
                аббат
                аббатство
                аббревиатура
                Абвёр""";
        Files.writeString(file, content);
        WordleDictionary dict = WordleDictionaryLoader.loadDictionary(file.toString());
        assertEquals(2, dict.getWords().size());
        assertTrue(dict.contains("аббат"));
        assertTrue(dict.contains("абвер"));
        assertFalse(dict.contains("абак"));
        assertFalse(dict.contains("аббатство"));
        assertFalse(dict.contains("аббревиатура"));
    }

    @Test
    void testLoadDictionaryWithIncorrectInput() throws IOException {
        assertThrows(DictionaryLoadException.class,
                () -> WordleDictionaryLoader.loadDictionary("not_existing_file.txt"));

        Path file = tempDir.resolve("words.txt");
        String content = """
                абазия
                абак
                аббатство
                """;
        Files.writeString(file, content);
        assertThrows(DictionaryLoadException.class,
                () -> WordleDictionaryLoader.loadDictionary(file.toString()));
    }
}
