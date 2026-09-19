package ru.yandex.practicum;

import com.google.gson.Gson;

import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Wordle {

    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "wordle.log";
    private static final String SERVER_URL = "http://localhost:8080";

    public static void main(String[] args) {
        PrintWriter log = createLog();

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            WordleDictionaryLoader loader = new WordleDictionaryLoader();
            WordleDictionary dictionary = loader.loadDictionary(DICTIONARY_FILE, log);
            WordleGame game = new WordleGame(dictionary);

            log.println("Игра началась, слов в словаре: " + dictionary.size());
            System.out.println("Угадайте слово из 5 букв. Попыток: " + game.getStepsLeft());
            System.out.println("Пустая строка + Enter — получить подсказку.");

            playGame(game, scanner, log);

            if (game.isWon()) {
                System.out.println("Поздравляем! Слово угадано: " + game.getAnswer());
                sendStatistics(game, scanner, log);
            } else {
                System.out.println("Попытки закончились. Загаданное слово: " + game.getAnswer());
            }
            log.println("Игра завершена, победа: " + game.isWon());

        } catch (DictionaryLoadException | EmptyDictionaryException e) {
            log.println("Ошибка запуска игры: " + e.getMessage());
            System.out.println("Не удалось запустить игру: словарь недоступен.");
        } catch (RuntimeException e) {
            log.println("Внутренняя ошибка игры: " + e);
            System.out.println("Произошла внутренняя ошибка, подробности в логе.");
        } finally {
            log.close();
        }
    }

    private static void playGame(WordleGame game, Scanner scanner, PrintWriter log) {
        while (!game.isFinished()) {
            System.out.print("> ");
            String input = scanner.nextLine();
            String word = input.isBlank() ? game.suggestWord() : input;
            if (input.isBlank()) {
                System.out.println("Подсказка: " + word);
            }
            try {
                String hint = game.makeMove(word);
                System.out.println(word);
                System.out.println(hint);
            } catch (InvalidWordException | WordNotFoundInDictionaryException e) {
                System.out.println(e.getMessage());
                log.println("Некорректный ввод игрока: " + e.getMessage());
            }
        }
    }

    private static void sendStatistics(WordleGame game, Scanner scanner, PrintWriter log) {
        System.out.print("Введите ваш никнейм: ");
        String nickname = scanner.nextLine();
        GameResult result = new GameResult(nickname, game.getGuesses().size(), game.isUsedHint());
        Gson gson = new Gson();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest postRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL + "/stats"))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(result), StandardCharsets.UTF_8))
                    .build();
            client.send(postRequest, HttpResponse.BodyHandlers.ofString());

            HttpRequest getRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL + "/top?nickname="
                            + URLEncoder.encode(nickname, StandardCharsets.UTF_8)))
                    .GET()
                    .build();
            HttpResponse<String> topResponse = client.send(getRequest, HttpResponse.BodyHandlers.ofString());
            PlayerRank[] top = gson.fromJson(topResponse.body(), PlayerRank[].class);

            System.out.println("Топ-10 игроков:");
            for (PlayerRank rank : top) {
                System.out.println(rank.getRank() + ". " + rank.getNickname() + " — побед: " + rank.getWins());
            }
        } catch (Exception e) {
            // сетевой сбой не должен ронять игру — просто логируем и сообщаем игроку
            log.println("Не удалось отправить статистику на сервер: " + e);
            System.out.println("Не удалось связаться с сервером статистики (запущен ли WordleServer?).");
        }
    }

    private static PrintWriter createLog() {
        try {
            return new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            System.out.println("Не удалось создать лог-файл, продолжаем без логирования.");
            return new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        }
    }
}
