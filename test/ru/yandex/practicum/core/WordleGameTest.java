package ru.yandex.practicum.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.WordNotFoundException;
import ru.yandex.practicum.repository.WordleDictionary;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
        dictionary.addWord("слово");
        dictionary.addWord("солов");
        dictionary.addWord("абвгд");
        dictionary.addWord("ааааа");

        StringWriter logBuffer = new StringWriter();
        PrintWriter logWriter = new PrintWriter(logBuffer);

        game = new WordleGame(dictionary, logWriter);
    }

    @Test
    void generateMask_correctlyIdentifiesAllCases() {
        game.startNewGame();
        try {
            Field field = WordleGame.class.getDeclaredField("hiddenWord");
            field.setAccessible(true);
            field.set(game, "слово");
        } catch (Exception e) {
            fail(e);
        }

        assertEquals("+++++", game.guessLetter("слово"));
        assertEquals("+^^^^", game.guessLetter("солов"));
        assertEquals("--^--", game.guessLetter("абвгд"));
    }

    @Test
    void guessLetter_throwsWhenWordNotInDictionary() {
        game.startNewGame();
        assertThrows(WordNotFoundException.class, () -> game.guessLetter("тестт"));
    }

    @Test
    void guessLetter_throwsWhenWrongLength() {
        game.startNewGame();
        assertThrows(IllegalArgumentException.class, () -> game.guessLetter("коротко"));
        assertThrows(IllegalArgumentException.class, () -> game.guessLetter("оченьдлинноеслово"));
    }

    @Test
    void updateCandidates_filtersCorrectly() {
        game.startNewGame();
        try {
            java.lang.reflect.Field field = WordleGame.class.getDeclaredField("hiddenWord");
            field.setAccessible(true);
            field.set(game, "слово");
            field = WordleGame.class.getDeclaredField("candidateWords");
            field.setAccessible(true);
            field.set(game, dictionary.getFullList());
        } catch (Exception e) {
            fail(e);
        }

        game.guessLetter("солов");
        assertTrue(game.getHint().contains("слово") || game.getHint().equals("слово"));
    }

    @Test
    void getHint_returnsRandomFromCandidates() {
        game.startNewGame();
        String hint = game.getHint();
        assertTrue(dictionary.contains(hint));
    }
}