package ru.yandex.practicum.io.input;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.repository.WordleDictionary;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileDictionaryLoaderTest {
    @Test
    void load_readsFileCorrectly(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "Тестт\nЁлка\nкоротко\nтестт\n");

        WordleDictionary dict = new WordleDictionary();
        LocalFileDictionaryLoader loader = new LocalFileDictionaryLoader(new PrintWriter(System.out));

        loader.load(file.toString(), dict::addWord);

        assertEquals(1, dict.getSize());
        assertTrue(dict.contains("тестт"));
    }

    @Test
    void load_throwsWhenFileNotFound() {
        LocalFileDictionaryLoader loader = new LocalFileDictionaryLoader(new PrintWriter(System.out));
        assertThrows(Exception.class, () -> loader.load("несуществующий_файл.txt", s -> {
        }));
    }
}