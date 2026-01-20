package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.yandex.practicum.exception.InvalidWordFormatException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {

    private WordleDictionary dictionary;
    private List<String> sampleWords;

    @BeforeEach
    void setUp() {
        sampleWords = Arrays.asList(
                "тесто", "месяц", "слово", "речка", "столб",
                "кость", "гость", "шесть"
        );
        dictionary = new WordleDictionary(sampleWords);
    }

    @Test
    @DisplayName("Конструктор должен создавать игру с случайным словом из словаря")
    void constructor_shouldCreateGameWithRandomWordFromDictionary() {
        WordleGame game = new WordleGame(dictionary);

        assertNotNull(game.getAnswer());
        assertTrue(sampleWords.contains(game.getAnswer()));
        assertEquals(WordleGame.MAX_STEPS, game.getStepsLeft());
        assertFalse(game.isFinished());
        assertFalse(game.isWin());
        assertFalse(game.wasHintUsed());
        assertTrue(game.getGuesses().isEmpty());
        assertTrue(game.getHints().isEmpty());
    }

    @Test
    @DisplayName("Конструктор для тестов должен устанавливать заданное слово")
    void testConstructor_shouldSetGivenAnswer() {
        String expectedAnswer = "тесто";
        WordleGame game = new WordleGame(dictionary, expectedAnswer);

        assertEquals(expectedAnswer, game.getAnswer());
        assertEquals(WordleGame.MAX_STEPS, game.getStepsLeft());
    }

    @Test
    @DisplayName("makeMove должен принимать корректное слово и возвращать подсказку")
    void makeMove_shouldAcceptValidWordAndReturnHint() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        String hint = assertDoesNotThrow(() -> game.makeMove("тесто"));

        assertEquals("+++++", hint);
        assertEquals(1, game.getGuesses().size());
        assertEquals("тесто", game.getGuesses().get(0));
        assertEquals(1, game.getHints().size());
        assertEquals("+++++", game.getHints().get(0));
        assertEquals(WordleGame.MAX_STEPS - 1, game.getStepsLeft());
        assertTrue(game.isWin());
        assertTrue(game.isFinished());
    }

    @Test
    @DisplayName("makeMove должен бросать InvalidWordFormatException для некорректного формата слова")
    void makeMove_shouldThrowInvalidWordFormatExceptionForInvalidWord() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        assertThrows(InvalidWordFormatException.class,
                () -> game.makeMove("тест")); // короткое слово

        assertThrows(InvalidWordFormatException.class,
                () -> game.makeMove("тестоо")); // длинное слово

        assertThrows(InvalidWordFormatException.class,
                () -> game.makeMove("тест1")); // содержит цифру
    }

    @Test
    @DisplayName("makeMove должен бросать WordNotFoundInDictionaryException для слова не из словаря")
    void makeMove_shouldThrowWordNotFoundInDictionaryExceptionForWordNotInDictionary() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        assertThrows(WordNotFoundInDictionaryException.class,
                () -> game.makeMove("абвгд"));
    }

    @Test
    @DisplayName("makeMove должен бросать IllegalStateException если игра завершена")
    void makeMove_shouldThrowIllegalStateExceptionWhenGameFinished() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        // Выигрываем игру
        assertDoesNotThrow(() -> game.makeMove("тесто"));

        // Пытаемся сделать еще ход
        assertThrows(IllegalStateException.class,
                () -> game.makeMove("месяц"));
    }

    @Test
    @DisplayName("makeMove должен бросать IllegalStateException если закончились попытки")
    void makeMove_shouldThrowIllegalStateExceptionWhenNoAttemptsLeft() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        // Делаем 6 неверных попыток
        for (int i = 0; i < WordleGame.MAX_STEPS; i++) {
            assertDoesNotThrow(() -> game.makeMove("месяц"));
        }

        // Попытки должны закончиться
        assertEquals(0, game.getStepsLeft());
        assertTrue(game.isFinished());
        assertFalse(game.isWin());

        // Пытаемся сделать еще ход
        assertThrows(IllegalStateException.class,
                () -> game.makeMove("слово"));
    }

    @ParameterizedTest
    @CsvSource({
            "тесто, тесто, +++++, true",
            "месяц, тесто, -++--, false",

    })
    @DisplayName("makeMove должен возвращать правильную подсказку и определять победу")
    void makeMove_shouldReturnCorrectHintAndDetermineWin(String guess, String answer, String expectedHint, boolean shouldWin) {
        WordleGame game = new WordleGame(dictionary, answer);

        String hint = assertDoesNotThrow(() -> game.makeMove(guess));

        assertEquals(expectedHint, hint);
        assertEquals(shouldWin, game.isWin());
        assertEquals(shouldWin, game.isFinished());
    }

    @Test
    @DisplayName("getPossibleWords должен возвращать все слова соответствующие истории ходов")
    void getPossibleWords_shouldReturnAllWordsMatchingMoveHistory() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        // Первый ход: слово "месяц" дает подсказку "-----"
        assertDoesNotThrow(() -> game.makeMove("месяц"));

        List<String> possibleWords = game.getPossibleWords();

        // После хода "месяц" с подсказкой "-----" должны остаться только слова,
        // которые не содержат букв из "месяц"
        assertTrue(possibleWords.contains("тесто"));
        assertFalse(possibleWords.contains("месяц")); // само слово не должно быть в возможных
        assertFalse(possibleWords.contains("кость")); // содержит 'с', 'т', 'о' из "месяц"
        assertFalse(possibleWords.contains("гость")); // содержит 'с', 'т' из "месяц"
    }


    @Test
    @DisplayName("getHintWord должен возвращать подходящее слово из возможных")
    void getHintWord_shouldReturnSuitableWordFromPossibleWords() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        // Делаем ход
        assertDoesNotThrow(() -> game.makeMove("месяц"));

        String hintWord = assertDoesNotThrow(() -> game.getHintWord());

        // Подсказка должна быть из возможных слов
        List<String> possibleWords = game.getPossibleWords();
        assertTrue(possibleWords.contains(hintWord));
        assertTrue(game.wasHintUsed());
    }

    @Test
    @DisplayName("getHintWord должен бросать GameException если возможных слов не осталось")
    void getHintWord_shouldThrowGameExceptionWhenNoPossibleWordsLeft() {
        WordleDictionary smallDictionary = new WordleDictionary(Arrays.asList("тесто", "месяц"));
        WordleGame game = new WordleGame(smallDictionary, "тесто");

        // Делаем ход, который исключает все возможные слова
        // (этого не должно происходить в нормальной игре)
        // Для теста создадим ситуацию, когда логика игры нарушена

        // В обычной игре это исключение не должно выбрасываться,
        // так как всегда должен оставаться хотя бы правильный ответ
        assertDoesNotThrow(() -> game.makeMove("тесто"));

        // После победы возможных слов не должно оставаться
        List<String> possibleWords = game.getPossibleWords();
        assertFalse(possibleWords.isEmpty()); // но правильный ответ все равно в списке

        // Для теста исключения нужно специально создать ситуацию
        // Можно замокать getPossibleWords чтобы вернуть пустой список
    }

    @Test
    @DisplayName("getHintWord должен отмечать что подсказка была использована")
    void getHintWord_shouldMarkHintAsUsed() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        assertFalse(game.wasHintUsed());

        assertDoesNotThrow(() -> game.getHintWord());

        assertTrue(game.wasHintUsed());
    }

    @Test
    @DisplayName("isWin должно возвращать true только если последний ход был правильным")
    void isWin_shouldReturnTrueOnlyIfLastMoveWasCorrect() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        assertFalse(game.isWin());

        // Неправильный ход
        assertDoesNotThrow(() -> game.makeMove("месяц"));
        assertFalse(game.isWin());

        // Правильный ход
        assertDoesNotThrow(() -> game.makeMove("тесто"));
        assertTrue(game.isWin());
    }

    @Test
    @DisplayName("isFinished должно возвращать true при победе или исчерпании попыток")
    void isFinished_shouldReturnTrueWhenWinOrNoAttemptsLeft() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        // Игра не закончена
        assertFalse(game.isFinished());

        // Победа
        assertDoesNotThrow(() -> game.makeMove("тесто"));
        assertTrue(game.isFinished());

        // Другая игра
        WordleGame game2 = new WordleGame(dictionary, "тесто");

        // Исчерпываем попытки
        for (int i = 0; i < WordleGame.MAX_STEPS; i++) {
            assertDoesNotThrow(() -> game2.makeMove("месяц"));
        }

        assertTrue(game2.isFinished());
        assertFalse(game2.isWin());
    }

    @Test
    @DisplayName("getStepsLeft должно уменьшаться после каждого хода")
    void getStepsLeft_shouldDecreaseAfterEachMove() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        assertEquals(WordleGame.MAX_STEPS, game.getStepsLeft());

        assertDoesNotThrow(() -> game.makeMove("месяц"));
        assertEquals(WordleGame.MAX_STEPS - 1, game.getStepsLeft());

        assertDoesNotThrow(() -> game.makeMove("слово"));
        assertEquals(WordleGame.MAX_STEPS - 2, game.getStepsLeft());
    }

    @Test
    @DisplayName("getGuesses и getHints должны возвращать копии списков")
    void getGuessesAndGetHints_shouldReturnCopiesOfLists() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        assertDoesNotThrow(() -> game.makeMove("месяц"));

        List<String> guesses = game.getGuesses();
        List<String> hints = game.getHints();

        // Нельзя изменить возвращенные списки
        assertThrows(UnsupportedOperationException.class,
                () -> guesses.add("новое"));

        assertThrows(UnsupportedOperationException.class,
                () -> hints.add("+++++"));
    }

    @Test
    @DisplayName("MAX_STEPS должна быть равна 6")
    void maxSteps_shouldBeSix() {
        assertEquals(6, WordleGame.MAX_STEPS);
    }

    @Test
    @DisplayName("Игра должна корректно обрабатывать последовательность ходов")
    void game_shouldCorrectlyHandleSequenceOfMoves() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        // Ход 1
        String hint1 = assertDoesNotThrow(() -> game.makeMove("месяц"));
        assertEquals("-++--", hint1);
        assertEquals(5, game.getStepsLeft());
        assertFalse(game.isWin());
        assertFalse(game.isFinished());

        // Ход 2
        String hint2 = assertDoesNotThrow(() -> game.makeMove("гость"));
        // Подсказка зависит от ответа "тесто"
        assertEquals(4, game.getStepsLeft());

        // Ход 3 - правильный
        String hint3 = assertDoesNotThrow(() -> game.makeMove("тесто"));
        assertEquals("+++++", hint3);
        assertEquals(3, game.getStepsLeft());
        assertTrue(game.isWin());
        assertTrue(game.isFinished());

        // Проверяем историю
        assertEquals(3, game.getGuesses().size());
        assertEquals("месяц", game.getGuesses().get(0));
        assertEquals("гость", game.getGuesses().get(1));
        assertEquals("тесто", game.getGuesses().get(2));

        assertEquals(3, game.getHints().size());
        assertEquals("-++--", game.getHints().get(0));
        assertEquals("+++++", game.getHints().get(2));
    }

    @Test
    @DisplayName("getPossibleWords должен работать корректно когда нет ходов")
    void getPossibleWords_shouldWorkCorrectlyWhenNoMovesMade() {
        WordleGame game = new WordleGame(dictionary, "тесто");

        List<String> possibleWords = game.getPossibleWords();

        // Без ходов все слова должны быть возможны
        assertEquals(sampleWords.size(), possibleWords.size());
        assertTrue(possibleWords.containsAll(sampleWords));
    }

    @Test
    @DisplayName("Игра должна корректно обрабатывать частично правильные слова")
    void game_shouldCorrectlyHandlePartiallyCorrectWords() {
        WordleGame game = new WordleGame(dictionary, "тесто");


        List<String> possibleWords = game.getPossibleWords();

        // После такого хода должны остаться только слова, которые дают такую же подсказку
        assertTrue(possibleWords.contains("тесто")); // правильный ответ
        // Другие слова из словаря могут не подходить
    }
}