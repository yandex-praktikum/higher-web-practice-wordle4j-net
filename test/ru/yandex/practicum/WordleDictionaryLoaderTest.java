package ru.yandex.practicum;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class WordleDictionaryLoaderTest {

    WordleDictionaryLoader  wordleDictionaryLoader;
    PrintWriter log;

    @BeforeEach
    public void init() throws IOException {
        File logFile = File.createTempFile("log", ".txt");
        log = new PrintWriter(logFile);
        this.wordleDictionaryLoader = new WordleDictionaryLoader(log);
    }

    @AfterEach
    public void close() {
        log.close();
    }

    @Test
    public void testLoadEmptyFile() throws IOException {
        File tempFile = File.createTempFile("words_ru", ".txt");
        wordleDictionaryLoader.loadDictionary(tempFile);
        assertEquals(Set.of(), wordleDictionaryLoader.getDictionary(), " word should be added");
    }

    @Test
    public void testLoadNotFile() {
        File tempFile = new File("words_ru", ".txt");
        assertThrows(FileNotFoundException.class, () -> wordleDictionaryLoader.loadDictionary(tempFile));
    }

    @Test
    public void testAddCorrectWord() {
        String normalWord = "барак";
        wordleDictionaryLoader.addWord(normalWord);
        assertEquals(Set.of(normalWord), wordleDictionaryLoader.getDictionary(), " word should be added");
    }

    @Test
    public void testAddLongWord() {
        String normalWord = "баракбарак";
        wordleDictionaryLoader.addWord(normalWord);
        assertEquals(Set.of(), wordleDictionaryLoader.getDictionary(), " word shouldn't be added");
    }
    @Test
    public void testAddShortWord() {
        String normalWord = "бара";
        wordleDictionaryLoader.addWord(normalWord);
        assertEquals(Set.of(), wordleDictionaryLoader.getDictionary(), " word shouldn't be added");
    }
    @Test
    public void testAddCorrectWordWithYo() {
        String normalWord = "ёжики";
        wordleDictionaryLoader.addWord(normalWord);
        assertEquals(Set.of(normalWord.replace("ё", "е")), wordleDictionaryLoader.getDictionary(), " word should be added");
    }
}
