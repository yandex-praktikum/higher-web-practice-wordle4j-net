package ru.yandex.practicum;

import ru.yandex.practicum.exception.GameException;
import ru.yandex.practicum.exception.InvalidWordFormatException;
import ru.yandex.practicum.exception.SystemException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.io.FileWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.util.Scanner;

public class
Wordle {
    private static final String SERVER_URL = "http://localhost:8080";
    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "wordle.log";

    public static void main(String[] args) {
        try (
                PrintWriter log = new PrintWriter(new FileWriter(LOG_FILE), true);
                Scanner scanner = new Scanner(System.in)
        ) {
            log.println("=== Wordle started ===");

            WordleDictionaryLoader loader = new WordleDictionaryLoader();
            WordleDictionary dictionary = loader.load(DICTIONARY_FILE);

            WordleGame game = new WordleGame(dictionary);

            runGame(game, scanner, log);

            log.println("=== Wordle finished ===");

        } catch (SystemException e) {
            System.err.println("Системная ошибка. Подробности в логе.");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Неожиданная ошибка. Подробности в логе.");
            e.printStackTrace();
        }
    }

    private static void runGame(
            WordleGame game,
            Scanner scanner,
            PrintWriter log
    ) {
        while (!game.isFinished()) {
            System.out.println("Введите слово из 5 букв (Enter — подсказка):");

            String input = scanner.nextLine()
                    .trim()
                    .toLowerCase()
                    .replace('ё', 'е');

            try {
                if (input.isEmpty()) {
                    String hint = game.getHintWord();
                    System.out.println("Подсказка: " + hint);
                    log.println("Hint requested: " + hint);
                    continue;
                }

                String result = game.makeMove(input);

                System.out.println(input);
                System.out.println(result);

                log.println("Move: " + input + " -> " + result);

            } catch (InvalidWordFormatException | WordNotFoundInDictionaryException e) {
                System.out.println(e.getMessage());
                log.println("Validation error: " + e.getMessage());

            } catch (GameException e) {
                System.out.println("Ошибка игры: " + e.getMessage());
                log.println("Game error: " + e.getMessage());
                throw new RuntimeException(e);
            }
        }

        finishGame(game, log, scanner);

    }

    private static void finishGame(
            WordleGame game,
            PrintWriter log,
            Scanner scanner
    ) {
        if (game.isWin()) {
            System.out.println("Поздравляем! Вы угадали слово!");
            System.out.println("Слово: " + game.getAnswer());

            int stepsUsed = WordleGame.MAX_STEPS - game.getStepsLeft();
            System.out.println("Попыток использовано: " + stepsUsed);

            System.out.print("Введите ваш никнейм: ");
            String nickname = scanner.nextLine().trim();

            try {
                sendResultToServer(nickname, stepsUsed, game.wasHintUsed());
                String top = requestTopFromServer();

                System.out.println("\n Топ игроков:");
                System.out.println(top);

                log.println("Result sent to server for: " + nickname);

            } catch (Exception e) {
                System.out.println("Не удалось отправить статистику на сервер.");
                log.println("Server communication error: " + e.getMessage());
            }

        } else {
            System.out.println("Вы проиграли :(");
            System.out.println("Загаданное слово: " + game.getAnswer());
        }

        log.println("Hints used: " + game.wasHintUsed());
        log.println("Guesses: " + game.getGuesses());
        log.println("Results: " + game.getHints());
    }

    private static void sendResultToServer(
            String nickname,
            int steps,
            boolean hintUsed
    ) throws Exception {

        String json = String.format(
                "{ \"nickname\": \"%s\", \"steps\": %d, \"hintUsed\": %b }",
                nickname, steps, hintUsed
        );

        HttpURLConnection connection =
                (HttpURLConnection) new java.net.URL(SERVER_URL + "/result")
                        .openConnection();

        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty(
                "Content-Type", "application/json; charset=utf-8");

        try (OutputStream os = connection.getOutputStream()) {
            os.write(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }

        if (connection.getResponseCode() != 200) {
            throw new RuntimeException("Server returned error");
        }

        connection.disconnect();
    }

    private static String requestTopFromServer() throws Exception {
        HttpURLConnection connection =
                (HttpURLConnection) new java.net.URL(SERVER_URL + "/top")
                        .openConnection();

        connection.setRequestMethod("GET");

        StringBuilder response = new StringBuilder();

        try (InputStream is = connection.getInputStream()) {
            byte[] buffer = is.readAllBytes();
            response.append(new String(
                    buffer, java.nio.charset.StandardCharsets.UTF_8));
        }

        connection.disconnect();

        return response.toString();
    }
}
