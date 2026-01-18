package ru.yandex.practicum;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WordleGameTest {
    private PrintWriter log;
    private WordleDictionary wordleDictionary;
    private WordleGame wordleGame;

    @BeforeEach
    public void init() throws IOException {
        File logFile = File.createTempFile("log", ".txt");
        log = new PrintWriter(logFile);
        wordleDictionary = new WordleDictionary(new ArrayList<>(), log);
        wordleGame = new WordleGame(wordleDictionary, log);
    }

    @AfterEach
    public void close() {
        log.close();
    }

    @Test
    public void testClues() {
        wordleGame.setAnswer("топор");
        assertEquals("^+^+^", wordleGame.getClue("ооооо"));
        assertEquals("^^^^+", wordleGame.getClue("ррррр"));
        assertEquals("+++++", wordleGame.getClue("топор"));
        assertEquals("-----", wordleGame.getClue("ыыыыы"));
        assertEquals("^-+++", wordleGame.getClue("репор"));
    }

}
