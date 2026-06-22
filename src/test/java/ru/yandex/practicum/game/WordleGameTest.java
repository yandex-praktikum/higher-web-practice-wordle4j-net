package ru.yandex.practicum.game;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.exceptions.EmptyHintDictionaryException;
import ru.yandex.practicum.exceptions.WordLengthException;
import ru.yandex.practicum.exceptions.WordNotFoundException;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {
    private static WordleDictionary dictionary;
    @TempDir
    static Path tempDir;
    WordleGame game;
    String answer;
    String otherWord;

    @BeforeAll
    static void createDictionary() throws IOException {
        Path file = tempDir.resolve("words.txt");
        String content = """
                абазия
                абак
                аббат
                аббатство
                аббревиатура
                Абвёр""";
        Files.writeString(file, content);
        dictionary = WordleDictionaryLoader.loadDictionary(file.toString());
    }

    @BeforeEach
    void createGame() {
        game = new WordleGame(dictionary);
        answer = game.getAnswer();
        otherWord = dictionary.getWords().stream()
                .filter(word -> !word.equals(answer))
                .findFirst()
                .get();
    }

    @Test
    void testInitializedGameConditions() {
        assertEquals(WordleGame.MAX_STEPS, game.getSteps());
        assertFalse(game.isSuccess());
        assertFalse(game.isOver());
        assertFalse(game.getAnswer().isBlank());
        assertTrue(dictionary.contains(game.getAnswer()));
        assertEquals(2, dictionary.getWords().size());
    }

    @Test
    void shouldWinIfCorrectInput() throws WordLengthException, WordNotFoundException {
        game.checkWord(answer);
        assertEquals(WordleGame.MAX_STEPS - 1, game.getSteps());
        assertTrue(game.isSuccess());
        assertTrue(game.isOver());
    }

    @Test
    void shouldWinIfCorrectInputOnLastStep() throws WordLengthException, WordNotFoundException {
        while (game.getSteps() != 1) {
            game.checkWord(otherWord);
        }
        game.checkWord(answer);
        assertEquals(0, game.getSteps());
        assertTrue(game.isSuccess());
        assertTrue(game.isOver());
    }

    @Test
    void shouldFailIfNotGuess() throws WordLengthException, WordNotFoundException {
        while (game.getSteps() != 0) {
            game.checkWord(otherWord);
        }
        assertFalse(game.isSuccess());
        assertTrue(game.isOver());
    }

    @Test
    void shouldThrowIfIncorrectInput() {
        assertThrows(WordLengthException.class, () -> game.checkWord("AAaa"));
        assertThrows(WordNotFoundException.class, () -> game.checkWord("AAaaa"));
    }

    @Test
    void shouldReturnCorrectMask() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String word = "baaac";
        String answer = "ababa";
        // Вызов метода getWordMask для обхода проверок на присутствие слов в словаре в checkWord
        Method method = WordleGame.class.getDeclaredMethod("getWordMask", String.class, String.class);
        method.setAccessible(true);
        assertEquals("+++++", method.invoke(game, answer, answer));
        assertEquals("^^+^-", method.invoke(game, word, answer));
        assertEquals("^^+-^", method.invoke(game, answer, word));
    }

    @Test
    void testGetHint() throws EmptyHintDictionaryException, WordLengthException, WordNotFoundException {
        assertDoesNotThrow(() -> game.getHint());
        assertTrue(dictionary.contains(game.getHint()));
        // Проверяем неподходящее слово
        game.checkWord(otherWord);
        // В реестре подсказок остается одно слово - правильный ответ
        assertEquals(answer, game.getHint());
    }
}
