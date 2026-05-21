package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.DictionaryEmptyException;
import ru.yandex.practicum.exception.DictionaryFileNotFoundException;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {

    private static PrintWriter log;

    @BeforeAll
    static void initLog() {
        log = new PrintWriter(System.out, true);
    }

    @Test
    void loadFiltersFiveLetterWords() throws Exception {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.load("test/test_words.txt");
        assertFalse(dictionary.isEmpty());
        assertEquals(6, dictionary.size());
        assertTrue(dictionary.contains("герой"));
        assertTrue(dictionary.contains("брюки"));
        assertFalse(dictionary.contains("абажур"));
    }

    @Test
    void loadMissingFileThrows() {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        assertThrows(DictionaryFileNotFoundException.class,
                () -> loader.load("missing_dictionary.txt"));
    }

    @Test
    void loadEmptyDictionaryThrows() throws IOException {
        Path tempFile = Files.createTempFile("empty", ".txt");
        Files.writeString(tempFile, "длинноеслово\n", StandardCharsets.UTF_8);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        assertThrows(DictionaryEmptyException.class, () -> loader.load(tempFile.toString()));
    }
}
