package ru.yandex.practicum;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/*
 * HTTP-клиент для отправки победы и запроса топа игроков.
 */
public class WordleHttpClient {

    private final PrintWriter log;
    private final HttpClient httpClient;
    private final String baseUrl;

    public WordleHttpClient(PrintWriter log) {
        this(log, WordleConstants.SERVER_HOST, WordleConstants.SERVER_PORT);
    }

    public WordleHttpClient(PrintWriter log, String host, int port) {
        this.log = log;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.baseUrl = "http://" + host + ":" + port;
    }

    public void submitWin(String nickname, int steps, boolean usedHints) throws IOException, InterruptedException {
        String json = JsonUtil.toWinSubmissionJson(nickname, steps, usedHints);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + WordleConstants.STATS_POST_PATH))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Сервер вернул код: " + response.statusCode());
        }
        log.println("Статистика отправлена: " + nickname);
    }

    public String fetchTop(String nickname) throws IOException, InterruptedException {
        String uri = baseUrl + WordleConstants.TOP_GET_PATH;
        if (nickname != null && !nickname.isBlank()) {
            uri += "?nickname=" + java.net.URLEncoder.encode(nickname, StandardCharsets.UTF_8);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Сервер вернул код: " + response.statusCode());
        }
        return response.body();
    }
}
