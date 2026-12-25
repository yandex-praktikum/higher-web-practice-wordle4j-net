package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleDictionaryLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsValidUtf8AndLogsResult() throws Exception {
        Path dictionaryFile = tempDir.resolve("words.txt");
        Files.write(dictionaryFile, List.of("АББАТ", "кот", "ёжики", "арбуз", "слово", "АББАТ"),
                StandardCharsets.UTF_8);
        StringWriter logBuffer = new StringWriter();
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(logBuffer, true));

        WordleDictionary dictionary = loader.load(dictionaryFile.toString());

        assertEquals(List.of("аббат", "ежики", "арбуз", "слово"), dictionary.getWords());
        assertTrue(logBuffer.toString().contains("слов: 4"));
    }

    @Test
    void leadingUtf8BomDoesNotDiscardFirstWord() throws Exception {
        Path dictionaryFile = tempDir.resolve("bom-words.txt");
        Files.writeString(dictionaryFile, "\uFEFFАББАТ\nарбуз\n", StandardCharsets.UTF_8);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(new StringWriter(), true));

        WordleDictionary dictionary = loader.load(dictionaryFile.toString());

        assertEquals(List.of("аббат", "арбуз"), dictionary.getWords());
    }

    @Test
    void loadsFullProjectDictionary() throws Exception {
        Path realDictionary = Path.of("words_ru.txt");
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(new StringWriter(), true));

        WordleDictionary dictionary = loader.load(realDictionary.toString());

        // В файле словаря 20 пар слов, различающихся только буквой ё/е; после нормализации остаётся 4143.
        assertEquals(4143, dictionary.size());
        assertTrue(dictionary.contains("герой"));
        assertTrue(dictionary.getWords().stream().allMatch(word -> word.length() == 5));
    }

    @Test
    void missingFileProducesDictionaryLoadException() {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(new StringWriter(), true));
        DictionaryLoadException exception = assertThrows(DictionaryLoadException.class,
                () -> loader.load(tempDir.resolve("missing.txt").toString()));
        assertTrue(exception.getMessage().contains("не найден"));
    }

    @Test
    void emptyFileProducesDictionaryLoadException() throws IOException {
        Path dictionaryFile = tempDir.resolve("empty.txt");
        Files.write(dictionaryFile, new byte[0]);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(new StringWriter(), true));
        DictionaryLoadException exception = assertThrows(DictionaryLoadException.class,
                () -> loader.load(dictionaryFile.toString()));
        assertTrue(exception.getMessage().contains("пуст"));
    }

    @Test
    void fileWithoutFiveLetterRussianWordsProducesDictionaryLoadException() throws IOException {
        Path dictionaryFile = tempDir.resolve("invalid-words.txt");
        Files.writeString(dictionaryFile, "кот\nдом-лад\nhello\n", StandardCharsets.UTF_8);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(new StringWriter(), true));
        DictionaryLoadException exception = assertThrows(DictionaryLoadException.class,
                () -> loader.load(dictionaryFile.toString()));
        assertTrue(exception.getMessage().contains("подходящих слов"));
    }

    @Test
    void invalidUtf8ProducesDictionaryLoadException() throws IOException {
        Path dictionaryFile = tempDir.resolve("bad-utf8.txt");
        Files.write(dictionaryFile, new byte[]{(byte) 0xC3, (byte) 0x28, (byte) 0xFF});
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(new StringWriter(), true));
        DictionaryLoadException exception = assertThrows(DictionaryLoadException.class,
                () -> loader.load(dictionaryFile.toString()));
        assertTrue(exception.getMessage().contains("UTF-8"));
    }

    @Test
    void blankPathProducesDictionaryLoadException() {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(new StringWriter(), true));
        assertThrows(DictionaryLoadException.class, () -> loader.load("   "));
    }

    @Test
    void logFileIsCreatedAndWrittenInUtf8() throws Exception {
        Path logFile = tempDir.resolve("wordle.log");
        try (PrintWriter log = WordleLog.open(logFile.toString())) {
            log.println("проверка журнала");
        }
        assertEquals("проверка журнала" + System.lineSeparator(),
                Files.readString(logFile, StandardCharsets.UTF_8));
    }

    @Test
    void logOpenOnDirectoryProducesLogFileException() {
        assertThrows(LogFileException.class, () -> WordleLog.open(tempDir.toString()));
    }
}
