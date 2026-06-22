package ru.yandex.practicum.game;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WordleDictionaryTest {
    private static WordleDictionary dictionary;
    @TempDir
    static Path tempDir;

    @BeforeAll
    static void createDictionary() throws IOException {
        Path file = tempDir.resolve("words.txt");
        String content = """
                абазия
                абак
                аббат
                аббатство
                аббревиатура
                Абвёр""";
        Files.writeString(file, content);
        dictionary = WordleDictionaryLoader.loadDictionary(file.toString());
    }

    @Test
    void testContains() {
        assertTrue(dictionary.contains("аббат"));
        assertTrue(dictionary.contains("абвер"));
        assertFalse(dictionary.contains("аббревиатура"));
    }

    @Test
    void testGetRandom() {
        String randomWord = dictionary.getRandomWord();
        assertTrue(dictionary.contains(randomWord));
    }
}
