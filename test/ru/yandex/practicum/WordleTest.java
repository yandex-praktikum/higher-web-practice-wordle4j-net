package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleTest {

    private StringWriter logBuffer;
    private PrintWriter log;

    @BeforeEach
    void setUpLog() {
        logBuffer = new StringWriter();
        log = new PrintWriter(logBuffer, true);
    }

    @Test
    void consoleLoopShowsInputErrorsKeepsAttemptsAndWins() throws Exception {
        WordleGame game = new WordleGame(
                new WordleDictionary(Arrays.asList("гонец", "герой", "слово", "арбуз", "тесто")),
                "герой", log, new Random(1));
        BufferedReader in = new BufferedReader(new StringReader("кот\nабвгд\nгонец\nГЕРОЙ\n"));
        StringWriter outBuffer = new StringWriter();
        PrintWriter out = new PrintWriter(outBuffer, true);

        Wordle.play(game, in, out, log, null);

        String output = outBuffer.toString();
        assertTrue(output.contains("Слово должно состоять из пяти русских букв"));
        assertTrue(output.contains("Слова «абвгд» нет в словаре"));
        assertTrue(output.contains("гонец -> +^-^-"));
        assertTrue(output.contains("герой -> +++++"));
        assertTrue(output.contains("Вы победили! Загаданное слово: герой."));
        assertEquals(2, game.getAttempts().size());
        assertEquals(4, game.getStepsRemaining());
        assertEquals(3, countOccurrences(output, "Осталось попыток: 6."));
        assertEquals(1, countOccurrences(output, "Осталось попыток: 5."));
        assertTrue(logBuffer.toString().contains("Ввод отклонён"));
        assertTrue(logBuffer.toString().contains("Победа"));
    }

    @Test
    void pressingOnlyEnterPlaysComputerHintsUntilVictory() throws Exception {
        WordleGame game = new WordleGame(
                new WordleDictionary(List.of("арбуз", "герой", "слово")),
                "герой", log, new FirstChoiceRandom());
        BufferedReader in = new BufferedReader(new StringReader("\n\n"));
        StringWriter outBuffer = new StringWriter();
        PrintWriter out = new PrintWriter(outBuffer, true);

        Wordle.play(game, in, out, log, null);

        String output = outBuffer.toString();
        assertTrue(output.contains("Компьютер: арбуз -> -^---"));
        assertTrue(output.contains("Компьютер: герой -> +++++"));
        assertTrue(output.contains("Вы победили! Загаданное слово: герой."));
        assertTrue(game.hasUsedHint());
        assertEquals(List.of("арбуз", "герой"), game.getAttempts());
        assertEquals(2, game.getAttempts().size());
    }

    @Test
    void losingGameShowsAnswerAndDoesNotAskNickname() throws Exception {
        WordleGame game = new WordleGame(
                new WordleDictionary(Arrays.asList(
                        "герой", "арбуз", "слово", "тесто", "кошка", "мышка", "книга")),
                "герой", log, new Random(1));
        BufferedReader in = new BufferedReader(new StringReader(
                "арбуз\nслово\nтесто\nкошка\nмышка\nкнига\n"));
        StringWriter outBuffer = new StringWriter();
        PrintWriter out = new PrintWriter(outBuffer, true);

        Wordle.play(game, in, out, log, null);

        String output = outBuffer.toString();
        assertTrue(output.contains("Попытки закончились. Загаданное слово: герой."));
        assertFalse(output.contains("Введите никнейм"));
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertTrue(logBuffer.toString().contains("Поражение"));
    }

    @Test
    void endOfInputEndsGameGracefullyWithAnswer() throws Exception {
        WordleGame game = new WordleGame(
                new WordleDictionary(List.of("герой", "слово", "арбуз")),
                "герой", log, new Random(1));
        BufferedReader in = new BufferedReader(new StringReader(""));
        StringWriter outBuffer = new StringWriter();
        PrintWriter out = new PrintWriter(outBuffer, true);

        Wordle.play(game, in, out, log, null);

        assertTrue(outBuffer.toString().contains("Игра прервана. Загаданное слово: герой."));
        assertFalse(game.isFinished());
        assertTrue(logBuffer.toString().contains("Ввод завершён"));
    }

    @Test
    void printLeaderboardShowsBothTopAndPlayerOutsideTopTen() {
        StatisticsResponse response = new StatisticsResponse(
                List.of(new PlayerStats("Лидер", 5, 2, 0)),
                new StatisticsResponse.PlayerView(new PlayerStats("Игрок", 2, 3, 1), 11, false)
        );
        StringWriter outBuffer = new StringWriter();
        PrintWriter out = new PrintWriter(outBuffer, true);

        Wordle.printLeaderboard(response, out);

        String output = outBuffer.toString();
        assertTrue(output.contains("Топ-10 игроков по числу побед:"));
        assertTrue(output.contains("1. Лидер — побед: 5, лучший результат: 2 попыт., с подсказками: 0."));
        assertTrue(output.contains(
                "Ваше достижение: Игрок — вне топ-10, место: 11, побед: 2, лучший результат: 3 попыт., с подсказками: 1."));
    }

    private static int countOccurrences(String text, String fragment) {
        int count = 0;
        int from = 0;
        while ((from = text.indexOf(fragment, from)) >= 0) {
            count++;
            from += fragment.length();
        }
        return count;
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
