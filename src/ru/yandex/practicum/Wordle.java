package ru.yandex.practicum;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Wordle {
    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "wordle.log";
    private static final String SERVER_URL = "http://localhost:8080";

    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(LOG_FILE, StandardCharsets.UTF_8);
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.load(DICTIONARY_FILE);
            WordleGame game = new WordleGame(dictionary, log);

            System.out.println("Игра Wordle. Угадайте слово из " + game.getAnswer().length() + " букв.");
            System.out.println("Пустая строка — подсказка компьютера.");
            runGame(console, game);

            if (game.isWon()) {
                sendStatistic(console, game);
            } else {
                System.out.println("Попытки закончились. Ответ: " + game.getAnswer());
            }
        } catch (Exception exception) {
            try (PrintWriter errorLog = new PrintWriter(LOG_FILE, StandardCharsets.UTF_8)) {
                exception.printStackTrace(errorLog);
            } catch (IOException ignored) {
                exception.printStackTrace();
            }
            System.out.println("Произошла ошибка. Подробности записаны в " + LOG_FILE);
        }
    }

    private static void runGame(BufferedReader console, WordleGame game) throws IOException {
        while (!game.isFinished()) {
            System.out.println("Осталось попыток: " + game.getRemainingSteps());
            System.out.print("> ");
            String input = console.readLine();
            if (input == null) {
                return;
            }
            if (input.trim().isEmpty()) {
                String hint = game.suggest();
                System.out.println("Подсказка: " + hint);
                continue;
            }
            try {
                GuessResult result = game.guess(input);
                System.out.println(result.getWord());
                System.out.println(result.getPattern());
            } catch (WordleGameException exception) {
                System.out.println(exception.getMessage());
            }
        }
        if (game.isWon()) {
            System.out.println("Победа за " + game.getUsedSteps() + " шаг(ов).");
        }
    }

    private static void sendStatistic(BufferedReader console, WordleGame game) throws IOException {
        System.out.print("Введите никнейм для рейтинга: ");
        String nickname = console.readLine();
        if (nickname == null || nickname.trim().isEmpty()) {
            System.out.println("Статистика не отправлена: никнейм пустой.");
            return;
        }

        try {
            Gson gson = new Gson();
            PlayerStatistic statistic = new PlayerStatistic(nickname.trim(), game.getUsedSteps(), game.isHintsUsed());
            postJson(SERVER_URL + "/wins", gson.toJson(statistic));
            String leaderboardJson = get(SERVER_URL + "/leaderboard?nickname="
                    + URLEncoder.encode(nickname.trim(), StandardCharsets.UTF_8.name()));
            LeaderboardResponse response = gson.fromJson(leaderboardJson, LeaderboardResponse.class);
            printLeaderboard(response);
        } catch (IOException exception) {
            System.out.println("Не удалось отправить статистику. Запустите WordleServer и попробуйте снова.");
        }
    }

    private static void printLeaderboard(LeaderboardResponse response) {
        System.out.println("Рейтинг игроков:");
        int place = 1;
        for (LeaderboardEntry entry : response.getTop()) {
            System.out.println(place + ". " + entry.getNickname()
                    + " — побед: " + entry.getWins()
                    + ", лучший результат: " + entry.getBestSteps()
                    + ", с подсказками: " + entry.getGamesWithHints());
            place++;
        }
        if (response.getPlayer() != null) {
            LeaderboardEntry player = response.getPlayer();
            System.out.println("Ваш результат в рейтинге: " + player.getNickname()
                    + " — побед: " + player.getWins()
                    + ", лучший результат: " + player.getBestSteps());
        }
    }

    private static void postJson(String url, String json) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        connection.setDoOutput(true);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(bytes);
        }
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            throw new IOException("Server returned " + status);
        }
    }

    private static String get(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod("GET");
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            throw new IOException("Server returned " + status);
        }
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }
        return response.toString();
    }
}
