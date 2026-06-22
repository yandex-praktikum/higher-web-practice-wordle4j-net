package ru.yandex.practicum.server;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.Wordle;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static ru.yandex.practicum.Wordle.QUERY_STRING_NICKNAME;
import static ru.yandex.practicum.Wordle.SERVER_URL;

public class StatisticsHandlerTest {
    private WordleServer server;
    private StatisticsHandler handler;
    private WordleServerStatisticLoader loader;
    private Gson gson = new Gson();
    private Random random = new Random();
    private static final Integer PLAYERS_COUNT = 20;
    private static final Integer GAMES_COUNT = 1000;

    @TempDir
    Path tempDir;

    @BeforeEach
    void prepareStatistics() throws IOException {
        Path file = tempDir.resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString());
        for (int i = 0; i < GAMES_COUNT; ++i) {
            loader.addPlayerStatistics(
                    String.format("player%d", random.nextInt(0, PLAYERS_COUNT)),
                    new PlayerStatistics(random.nextInt(1,6), random.nextInt(0,6))
            );
        }
        server = new WordleServer(file.toString());
        server.start();
        handler = new StatisticsHandler(loader);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void testGetStatistics() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        for (int i = 0; i < PLAYERS_COUNT; ++i) {
            String nickname = String.format("player%d", i);
            URI url = URI.create(String.format("%s?%s=%s", SERVER_URL, QUERY_STRING_NICKNAME, nickname));
            HttpRequest request = HttpRequest.newBuilder().uri(url).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(StatisticsHandler.STATUS_CODE_200, response.statusCode());

            JsonElement responseJson = JsonParser.parseString(response.body());
            assertTrue(responseJson.isJsonArray());
            List<TopPlayerView> parsedStat = gson.fromJson(responseJson,
                    new Wordle.TopPlayerViewListTypeToken().getType());
            boolean isInTop = false;
            for (TopPlayerView playerView : parsedStat) {
                if (playerView.getNickname().equals(nickname)) {
                    isInTop = playerView.getPosition() <= StatisticsHandler.TOP_COUNT;
                }
            }
            assertEquals(isInTop ? StatisticsHandler.TOP_COUNT : StatisticsHandler.TOP_COUNT + 1, parsedStat.size());
        }
    }

    @Test
    void testPostStatistics() throws IOException, InterruptedException {
        // Проверяем текущую статистику игрока
        String nickname = "player1";
        HttpClient client = HttpClient.newHttpClient();
        URI url = URI.create(String.format("%s?%s=%s", SERVER_URL, QUERY_STRING_NICKNAME, nickname));
        HttpRequest request = HttpRequest
                .newBuilder()
                .uri(url)
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(StatisticsHandler.STATUS_CODE_200, response.statusCode());

        JsonElement responseJson = JsonParser.parseString(response.body());
        assertTrue(responseJson.isJsonArray());
        List<TopPlayerView> parsedStat = gson.fromJson(responseJson,
                new Wordle.TopPlayerViewListTypeToken().getType());
        TopPlayerView viewBeforePost = parsedStat.stream()
                .filter(w -> w.getNickname().equals(nickname))
                .findFirst()
                .get();

        // Публикуем статистику на сервере и проверяем, что число побед увеличится
        PlayerStatistics stat = new PlayerStatistics(3, 1);
        request = HttpRequest
                .newBuilder()
                .uri(url)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(stat)))
                .build();
        response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(StatisticsHandler.STATUS_CODE_201, response.statusCode());

        request = HttpRequest
                .newBuilder()
                .uri(url)
                .GET()
                .build();
        response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(StatisticsHandler.STATUS_CODE_200, response.statusCode());

        responseJson = JsonParser.parseString(response.body());
        assertTrue(responseJson.isJsonArray());
        parsedStat = gson.fromJson(responseJson,
                new Wordle.TopPlayerViewListTypeToken().getType());
        TopPlayerView viewAfterPost = parsedStat.stream()
                .filter(w -> w.getNickname().equals(nickname))
                .findFirst()
                .get();

        assertEquals(viewBeforePost.getWinsCount() + 1, viewAfterPost.getWinsCount());
    }
}
