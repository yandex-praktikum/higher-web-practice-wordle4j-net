package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordleTest {
    private WordleDictionary dictionary;
    private PrintWriter log;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary(Arrays.asList(
                "БЕРЁЗА",
                "актер",
                "балка",
                "банка",
                "барка",
                "замок",
                "лампа",
                "стол",
                "apple"
        ));
        log = new PrintWriter(System.out);
    }

    @Test
    void dictionaryNormalizesRussianWordsAndFiltersByLength() {
        assertTrue(dictionary.contains("береза"));
        assertTrue(dictionary.contains("берёза"));
        assertFalse(dictionary.contains("apple"));
        assertFalse(dictionary.contains("стол"));
    }

    @Test
    void wordlePatternHandlesExactAndMisplacedLetters() {
        assertEquals("?!..!", WordleGame.buildHintPattern("лампа", "балка"));
        assertEquals("!!!!!", WordleGame.buildHintPattern("балка", "балка"));
        assertEquals(".....", WordleGame.buildHintPattern("актер", "балка"));
    }

    @Test
    void guessRejectsInvalidInputWithoutSpendingStep() {
        WordleGame game = new WordleGame(dictionary, "балка", log);

        assertThrows(InvalidWordException.class, () -> game.guess("abcde"));
        assertEquals(WordleGame.MAX_STEPS, game.getRemainingSteps());
    }

    @Test
    void guessRejectsWordOutsideDictionary() {
        WordleGame game = new WordleGame(dictionary, "балка", log);

        assertThrows(WordNotFoundInDictionaryException.class, () -> game.guess("парта"));
        assertEquals(WordleGame.MAX_STEPS, game.getRemainingSteps());
    }

    @Test
    void gameWinsWhenAnswerIsGuessed() {
        WordleGame game = new WordleGame(dictionary, "балка", log);

        GuessResult result = game.guess("балка");

        assertEquals("!!!!!", result.getPattern());
        assertTrue(game.isWon());
        assertTrue(game.isFinished());
        assertEquals(1, game.getUsedSteps());
    }

    @Test
    void suggestionMatchesPreviousHints() {
        WordleGame game = new WordleGame(dictionary, "балка", log);
        game.guess("банка");

        String hint = game.suggest();

        assertEquals("балка", hint);
        assertTrue(game.isHintsUsed());
    }
}
