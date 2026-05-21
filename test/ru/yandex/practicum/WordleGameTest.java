package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.DictionaryEmptyException;
import ru.yandex.practicum.exception.GameStateException;
import ru.yandex.practicum.exception.InvalidAlphabetException;
import ru.yandex.practicum.exception.InvalidWordLengthException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.io.PrintWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {

    private PrintWriter log;
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeEach
    void setUp() throws DictionaryEmptyException {
        log = new PrintWriter(System.out, true);
        dictionary = new WordleDictionary(List.of(
                "герой", "гонец", "книга", "мечта", "трава", "шмель", "билет"));
        game = new WordleGame(dictionary, log, "герой");
    }

    @Test
    void winningMoveFinishesGame() throws Exception {
        String hint = game.makeMove("герой");
        assertEquals("+++++", hint);
        assertTrue(game.isWon());
        assertTrue(game.isFinished());
        assertEquals(5, game.getStepsLeft());
    }

    @Test
    void invalidLengthDoesNotConsumeStep() {
        assertThrows(InvalidWordLengthException.class, () -> game.makeMove("кни"));
        assertEquals(WordleConstants.MAX_STEPS, game.getStepsLeft());
    }

    @Test
    void invalidAlphabetDoesNotConsumeStep() {
        assertThrows(InvalidAlphabetException.class, () -> game.makeMove("hello"));
        assertEquals(WordleConstants.MAX_STEPS, game.getStepsLeft());
    }

    @Test
    void wordNotInDictionaryDoesNotConsumeStep() {
        assertThrows(WordNotFoundInDictionaryException.class, () -> game.makeMove("замок"));
        assertEquals(WordleConstants.MAX_STEPS, game.getStepsLeft());
    }

    @Test
    void emptyInputReturnsHintWithoutConsumingStep() throws Exception {
        String hint = game.makeMove("");
        assertNotNull(hint);
        assertEquals(WordleConstants.MAX_STEPS, game.getStepsLeft());
        assertTrue(game.isHintsUsed());
    }

    @Test
    void lossAfterSixMoves() throws Exception {
        game.makeMove("гонец");
        game.makeMove("книга");
        game.makeMove("мечта");
        game.makeMove("трава");
        game.makeMove("шмель");
        game.makeMove("билет");
        assertFalse(game.isWon());
        assertTrue(game.isFinished());
        assertEquals(0, game.getStepsLeft());
    }

    @Test
    void duplicateGuessThrows() throws Exception {
        game.makeMove("гонец");
        assertThrows(GameStateException.class, () -> game.makeMove("гонец"));
    }

    @Test
    void hintConsidersPreviousGuesses() throws Exception {
        WordleGame filteringGame = new WordleGame(
                new WordleDictionary(List.of("дутыш", "стыдь", "холод", "трава", "комок")),
                log,
                "дутыш");
        filteringGame.makeMove("комок");
        assertTrue(filteringGame.getCandidatesCount() > 1);

        String hint = filteringGame.makeHint();
        assertNotEquals("дутыш", hint);
        assertEquals("-----", WordleDictionary.analyzeGuess("комок", hint));
    }

    @Test
    void hintNarrowsCandidatesToAnswer() throws Exception {
        game.makeMove("гонец");
        assertEquals(1, game.getCandidatesCount());
        assertEquals("герой", game.getAnswer());
    }

    @Test
    void hintNeverRevealsAnswer() throws Exception {
        WordleGame dutishGame = new WordleGame(
                new WordleDictionary(List.of("дутыш", "стыдь", "холод", "трава", "комок")),
                log,
                "дутыш");
        dutishGame.makeMove("комок");
        dutishGame.makeMove("холод");
        dutishGame.makeMove("трава");
        String hint = dutishGame.makeHint();
        assertNotEquals("дутыш", hint);
    }

    @Test
    void candidatesShrinkAfterMove() throws Exception {
        int before = game.getCandidatesCount();
        game.makeMove("гонец");
        assertTrue(game.getCandidatesCount() < before);
        assertEquals(1, game.getCandidatesCount());
    }
}
