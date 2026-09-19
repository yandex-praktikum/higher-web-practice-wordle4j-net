package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {

    private final PrintWriter log = new PrintWriter(System.out);
    private final WordleDictionaryLoader loader = new WordleDictionaryLoader();

    @Test
    void loadsAndFiltersAndNormalizesWords(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("words.txt");
        // "слово"/"Слово" должны схлопнуться в одно слово, "тёлка" -> "телка",
        // "яблоко" (6 букв), "стол" (4 буквы) и "а-ля фуршет" (не одно слово) должны быть отсеяны
        Files.write(file, String.join("\n",
                "слово", "Слово", "тёлка", "книга", "яблоко", "стол", "а-ля фуршет"
        ).getBytes(StandardCharsets.UTF_8));

        WordleDictionary dictionary = loader.loadDictionary(file.toString(), log);

        assertEquals(3, dictionary.size());
        assertTrue(dictionary.contains("слово"));
        assertTrue(dictionary.contains("книга"));
        assertTrue(dictionary.contains("телка"));
        assertFalse(dictionary.contains("яблоко"));
    }

    @Test
    void throwsWhenFileMissing() {
        assertThrows(DictionaryLoadException.class,
                () -> loader.loadDictionary("несуществующий_файл.txt", log));
    }

    @Test
    void throwsWhenNoWordsMatchRules(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("empty.txt");
        Files.write(file, String.join("\n", "стол", "а-ля фуршет", "яблоко")
                .getBytes(StandardCharsets.UTF_8));

        assertThrows(EmptyDictionaryException.class,
                () -> loader.loadDictionary(file.toString(), log));
    }
}