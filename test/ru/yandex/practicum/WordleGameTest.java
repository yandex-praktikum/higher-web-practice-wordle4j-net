package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleGameTest {

    private StringWriter logBuffer;
    private PrintWriter log;

    @BeforeEach
    void setUpLog() {
        logBuffer = new StringWriter();
        log = new PrintWriter(logBuffer, true);
    }

    private WordleGame game(String answer, Random random, String... words) {
        return new WordleGame(new WordleDictionary(Arrays.asList(words)), answer, log, random);
    }

    @Test
    void publicConstructorChoosesWordFromDictionaryAndStartsWithSixAttempts() {
        WordleDictionary dictionary = new WordleDictionary(
                List.of("герой", "слово", "арбуз", "тесто", "кошка", "мышка", "книга"));
        WordleGame game = new WordleGame(dictionary, log);

        assertTrue(dictionary.contains(game.getAnswer()));
        assertEquals(WordleGame.MAX_ATTEMPTS, game.getStepsRemaining());
        assertFalse(game.isFinished());
        assertFalse(game.isWon());
        assertFalse(game.hasUsedHint());
        assertTrue(game.getAttempts().isEmpty());
        assertTrue(game.getFeedbacks().isEmpty());
        assertNull(game.getLastAttempt());
        assertNull(game.getLastFeedback());
    }

    @Test
    void invalidAndUnknownWordsDoNotSpendAttemptsOrAddHistory() {
        WordleGame game = game("герой", new Random(1), "герой", "слово", "арбуз");

        assertThrows(InvalidWordException.class, () -> game.submitGuess("кот"));
        assertThrows(InvalidWordException.class, () -> game.submitGuess("hello"));
        assertThrows(InvalidWordException.class, () -> game.submitGuess("   "));
        assertThrows(InvalidWordException.class, () -> game.submitGuess(null));
        WordNotFoundInDictionary exception = assertThrows(WordNotFoundInDictionary.class,
                () -> game.submitGuess("абвгд"));

        assertTrue(exception.getMessage().contains("абвгд"));
        assertEquals(6, game.getStepsRemaining());
        assertTrue(game.getAttempts().isEmpty());
        assertTrue(game.getFeedbacks().isEmpty());
        assertFalse(game.isFinished());
    }

    @Test
    void validGuessIsNormalizedStoredAndReturnsFeedback() throws Exception {
        WordleGame game = game("герой", new Random(1), "герой", "гонец", "слово");

        String feedback = game.submitGuess("  ГОНЕЦ  ");

        assertEquals("+^-^-", feedback);
        assertEquals(5, game.getStepsRemaining());
        assertEquals(List.of("гонец"), game.getAttempts());
        assertEquals(List.of("+^-^-"), game.getFeedbacks());
        assertEquals("гонец", game.getLastAttempt());
        assertEquals("+^-^-", game.getLastFeedback());
        assertFalse(game.isFinished());
        assertFalse(game.hasUsedHint());
        assertTrue(logBuffer.toString().contains("Ход: гонец -> +^-^-"));
    }

    @Test
    void correctGuessWinsAndFinishesGame() throws Exception {
        WordleGame game = game("герой", new Random(1), "герой", "гонец", "слово");

        assertEquals("+++++", game.submitGuess("ГЕРОЙ"));

        assertTrue(game.isWon());
        assertTrue(game.isFinished());
        assertEquals(5, game.getStepsRemaining());
        assertEquals(List.of("герой"), game.getAttempts());
        assertThrows(IllegalStateException.class, () -> game.submitGuess("слово"));
        assertThrows(IllegalStateException.class, game::submitHintGuess);
    }

    @Test
    void sixWrongGuessesLoseGame() throws Exception {
        String[] wrongGuesses = {"арбуз", "слово", "тесто", "кошка", "мышка", "книга"};
        WordleGame game = game("герой", new Random(1),
                "герой", "арбуз", "слово", "тесто", "кошка", "мышка", "книга");

        for (String wrongGuess : wrongGuesses) {
            assertFalse(game.isFinished());
            game.submitGuess(wrongGuess);
        }

        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(0, game.getStepsRemaining());
        assertEquals(6, game.getAttempts().size());
        assertEquals("книга", game.getLastAttempt());
        assertThrows(IllegalStateException.class, () -> game.submitGuess("арбуз"));
    }

    @Test
    void possibleWordsUseWholeHistoryAndExcludeAttempts() throws Exception {
        WordleGame game = game("герой", new Random(1), "герой", "гонец", "слово", "арбуз");

        game.submitGuess("гонец");
        List<String> candidates = game.findPossibleWords();

        assertEquals(List.of("герой"), candidates);
        for (String candidate : candidates) {
            assertEquals("+^-^-", WordleDictionary.calculateFeedback("гонец", candidate));
        }
    }

    @Test
    void hintAfterHistoryFindsOnlyConsistentWordAndWins() throws Exception {
        WordleGame game = game("герой", new FirstChoiceRandom(), "герой", "гонец", "слово");
        game.submitGuess("гонец");

        String feedback = game.submitHintGuess();

        assertEquals("+++++", feedback);
        assertEquals("герой", game.getLastAttempt());
        assertTrue(game.hasUsedHint());
        assertTrue(game.isWon());
        assertEquals(List.of("гонец", "герой"), game.getAttempts());
        assertTrue(logBuffer.toString().contains("Подсказка: герой -> +++++"));
    }

    @Test
    void repeatedHintsNeverRepeatWordsAndSpendAttempts() {
        WordleGame game = game("герой", new FirstChoiceRandom(), "арбуз", "герой", "слово", "тесто");

        String firstFeedback = game.submitHintGuess();
        String firstHint = game.getLastAttempt();
        assertNotEquals("+++++", firstFeedback);
        assertTrue(game.hasUsedHint());
        assertEquals(5, game.getStepsRemaining());

        game.submitHintGuess();

        assertEquals(2, game.getAttempts().size());
        assertNotEquals(firstHint, game.getAttempts().get(1));
        assertEquals(2, game.getAttempts().stream().distinct().count());
        assertEquals(4, game.getStepsRemaining());
    }

    @Test
    void constructorRejectsAnswerOutsideDictionary() {
        assertThrows(IllegalArgumentException.class,
                () -> game("абвгд", new Random(1), "герой", "слово"));
        assertThrows(IllegalArgumentException.class,
                () -> game("кот", new Random(1), "герой", "слово"));
    }

    private static final class FirstChoiceRandom extends Random {
        @Override
        public int nextInt(int bound) {
            if (bound <= 0) {
                throw new IllegalArgumentException("bound must be positive");
            }
            return 0;
        }
    }
}
