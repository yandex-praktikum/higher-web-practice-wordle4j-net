package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.WordleGameException;
import java.io.PrintWriter;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class WordleTest {

    private WordleGame game;
    private WordleDictionary dictionary;
    private PrintWriter testLogWriter;

    @BeforeEach
    void setUp() {
        testLogWriter = new PrintWriter(System.out, true);
        dictionary = new WordleDictionary(List.of("капот"));
        game = new WordleGame(dictionary, testLogWriter);
    }

    @Test
    void returnFivePluses() {
        String result = game.guess("капот");
        assertEquals("+++++", result);
    }

    @Test
    void returnCorrectSigns() throws WordleGameException {
        WordleDictionary personalDictionary = new WordleDictionary(List.of("абзац", "аббат"));
        WordleGame testGame = new WordleGame(personalDictionary, testLogWriter);
        assertEquals("++-+-", testGame.guess("аббат"));
    }

    @Test
    void throwExceptionWhenWordLengthInvalid() {
        assertThrows(WordleGameException.class, () -> {
            game.guess("автомобиль");
        });
    }

    @Test
    void throwExceptionWhenWordIsNotInDictionary() {
        assertThrows(WordleGameException.class, () -> {
            game.guess("ааааа");
        });
    }

    @Test
    void minesStepsOnValidGuess() {
        int initialSteps = game.getSteps();
        game.guess("капот");
        assertEquals(initialSteps - 1, game.getSteps());
    }

    @Test
    void giveHelp() {
        String help = game.getHelp();
        assertNotNull(help);
        assertTrue(dictionary.getWords().contains(help));
    }
}
