package ru.yandex.practicum;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class WordleDictionaryTest {

    WordleDictionary  wordleDictionary;
    PrintWriter log;

    @BeforeEach
    public void init() throws IOException {
        File logFile = File.createTempFile("log", ".txt");
        log = new PrintWriter(logFile);
        wordleDictionary = new WordleDictionary(new ArrayList<>(), log);
    }

    @AfterEach
    public void close() {
        log.close();
    }

    @Test
    public void testCorrectWord() {
        assertFalse(wordleDictionary.isCorrectWord("^----", "топор", "ооооо"));
        assertTrue(wordleDictionary.isCorrectWord("^----", "топор", "атттт"));
        assertTrue(wordleDictionary.isCorrectWord("+^+++", "топор", "тапор"));
    }
}
