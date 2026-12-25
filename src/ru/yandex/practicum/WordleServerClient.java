package ru.yandex.practicum;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/**
 * Автор: D.Belousov (Ckomopox80).
 * HTTP-клиент для отправки результата и получения рейтинга.
 */
public class WordleServerClient {

    public static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(3);
    private final String baseUrl;
    private final PrintWriter log;
    private final HttpClient httpClient;
    private final Gson gson = new Gson();

    public WordleServerClient(String baseUrl, PrintWriter log) {
        String trimmed = baseUrl == null ? "" : baseUrl.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Не указан адрес сервера статистики");
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        this.baseUrl = trimmed;
        this.log = Objects.requireNonNull(log, "log");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    public PlayerStats sendResult(PlayerResult result) throws IOException, InterruptedException {
        if (result == null) {
            throw new IllegalArgumentException("Результат игрока не передан");
        }
        result.validate();
        String body = gson.toJson(result);
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(URI.create(baseUrl + "/stats"))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
        } catch (IllegalArgumentException e) {
            throw new IOException("Некорректный адрес сервера статистики: " + baseUrl, e);
        }
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 201) {
            throw new IOException("Сервер статистики вернул код " + response.statusCode() + ": " + response.body());
        }
        try {
            PlayerStats saved = gson.fromJson(response.body(), PlayerStats.class);
            if (saved == null || !saved.isValid()) {
                throw new IOException("Сервер статистики вернул некорректный результат");
            }
            log.println("Результат отправлен на сервер: " + saved.getNickname() + ", побед: " + saved.getWins());
            return saved;
        } catch (RuntimeException e) {
            throw new IOException("Сервер статистики вернул некорректный JSON", e);
        }
    }

    public StatisticsResponse getLeaderboard(String nickname) throws IOException, InterruptedException {
        String encodedNickname = URLEncoder.encode(nickname == null ? "" : nickname, StandardCharsets.UTF_8);
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(URI.create(baseUrl + "/stats?nickname=" + encodedNickname))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Accept", "application/json")
                    .GET()
                    .build();
        } catch (IllegalArgumentException e) {
            throw new IOException("Некорректный адрес сервера статистики: " + baseUrl, e);
        }
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("Сервер статистики вернул код " + response.statusCode() + ": " + response.body());
        }
        try {
            StatisticsResponse leaderboard = gson.fromJson(response.body(), StatisticsResponse.class);
            if (leaderboard == null || leaderboard.getTop() == null) {
                throw new IOException("Сервер статистики вернул неполный рейтинг");
            }
            for (PlayerStats stats : leaderboard.getTop()) {
                if (stats == null || !stats.isValid()) {
                    throw new IOException("Сервер статистики вернул некорректные данные рейтинга");
                }
            }
            StatisticsResponse.PlayerView player = leaderboard.getPlayer();
            if (player != null && !isValidPlayerView(player)) {
                throw new IOException("Сервер статистики вернул некорректные данные игрока");
            }
            log.println("Рейтинг получен: игроков в топе " + leaderboard.getTop().size());
            return leaderboard;
        } catch (RuntimeException e) {
            throw new IOException("Сервер статистики вернул некорректный JSON рейтинга", e);
        }
    }

    private static boolean isValidPlayerView(StatisticsResponse.PlayerView player) {
        String nickname = player.getNickname();
        return nickname != null
                && !nickname.trim().isEmpty()
                && nickname.trim().length() <= 50
                && nickname.chars().noneMatch(Character::isISOControl)
                && player.getWins() >= 1
                && player.getBestAttempts() >= 1
                && player.getBestAttempts() <= WordleGame.MAX_ATTEMPTS
                && player.getHintsUsed() >= 0
                && player.getHintsUsed() <= player.getWins()
                && player.getRank() >= 1;
    }
}
