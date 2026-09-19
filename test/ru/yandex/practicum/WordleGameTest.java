package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {

    private WordleDictionary singleWordDictionary(String word) {
        return new WordleDictionary(List.of(word));
    }

    @Test
    void makeMoveWithCorrectWordWinsGame() throws Exception {
        WordleGame game = new WordleGame(singleWordDictionary("слово"));
        String hint = game.makeMove("слово");
        assertEquals("+++++", hint);
        assertTrue(game.isWon());
        assertTrue(game.isFinished());
    }

    @Test
    void makeMoveWithInvalidLengthThrows() {
        WordleGame game = new WordleGame(singleWordDictionary("слово"));
        assertThrows(InvalidWordException.class, () -> game.makeMove("бык"));
    }

    @Test
    void makeMoveWithWordNotInDictionaryThrows() {
        WordleGame game = new WordleGame(singleWordDictionary("слово"));
        assertThrows(WordNotFoundInDictionaryException.class, () -> game.makeMove("книга"));
    }

    @Test
    void gameEndsAfterSixFailedAttempts() throws Exception {
        WordleDictionary dictionary = new WordleDictionary(List.of("слово", "книга"));
        WordleGame game = new WordleGame(dictionary);
        String wrongGuess = game.getAnswer().equals("слово") ? "книга" : "слово";
        for (int i = 0; i < 6; i++) {
            game.makeMove(wrongGuess);
        }
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
    }

    @Test
    void suggestWordReturnsWordFromDictionary() {
        WordleDictionary dictionary = new WordleDictionary(List.of("слово", "книга", "герой"));
        WordleGame game = new WordleGame(dictionary);
        String suggestion = game.suggestWord();
        assertTrue(dictionary.getWords().contains(suggestion));
        assertTrue(game.isUsedHint());
    }
}