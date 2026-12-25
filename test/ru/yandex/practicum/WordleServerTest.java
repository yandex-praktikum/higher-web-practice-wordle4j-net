package ru.yandex.practicum;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleServerTest {

    @TempDir
    Path tempDir;

    private StringWriter logBuffer;
    private PrintWriter log;
    private WordleServer server;
    private int port;

    @BeforeEach
    void startServer() throws Exception {
        logBuffer = new StringWriter();
        log = new PrintWriter(logBuffer, true);
        server = new WordleServer(0, tempDir.resolve("stats.json"), log);
        server.start();
        port = server.getPort();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop();
        }
    }

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> postRaw(String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl() + "/stats"))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return send(request);
    }

    @Test
    void clientSendsResultsAndReadsLeaderboardWithPlayer() throws Exception {
        WordleServerClient client = new WordleServerClient(baseUrl(), log);

        PlayerStats first = client.sendResult(new PlayerResult("Алиса", 4, false));
        assertEquals("Алиса", first.getNickname());
        assertEquals(1, first.getWins());
        assertEquals(4, first.getBestAttempts());
        assertEquals(0, first.getHintsUsed());

        PlayerStats second = client.sendResult(new PlayerResult("Алиса", 2, true));
        assertEquals(2, second.getWins());
        assertEquals(2, second.getBestAttempts());
        assertEquals(1, second.getHintsUsed());

        StatisticsResponse response = client.getLeaderboard("Алиса");
        assertEquals(1, response.getTop().size());
        assertEquals("Алиса", response.getTop().get(0).getNickname());
        assertNotNull(response.getPlayer());
        assertEquals(1, response.getPlayer().getRank());
        assertTrue(response.getPlayer().isInTop());
        assertEquals(2, response.getPlayer().getWins());
        assertEquals(2, response.getPlayer().getBestAttempts());
        assertEquals(1, response.getPlayer().getHintsUsed());
    }

    @Test
    void httpApiReturnsJsonAndValidatesInput() throws Exception {
        HttpResponse<String> invalidJson = postRaw("{");
        assertEquals(400, invalidJson.statusCode());
        assertTrue(invalidJson.body().contains("\"error\""));

        HttpResponse<String> missingField = postRaw("{\"nickname\":\"Алиса\",\"attempts\":3}");
        assertEquals(400, missingField.statusCode());
        assertTrue(missingField.body().contains("usedHint"));

        HttpResponse<String> wrongAttempts = postRaw(
                "{\"nickname\":\"Алиса\",\"attempts\":7,\"usedHint\":false}");
        assertEquals(400, wrongAttempts.statusCode());
        assertTrue(wrongAttempts.body().contains("Количество попыток"));

        HttpResponse<String> fractionalAttempts = postRaw(
                "{\"nickname\":\"Алиса\",\"attempts\":3.5,\"usedHint\":false}");
        assertEquals(400, fractionalAttempts.statusCode());
        assertTrue(fractionalAttempts.body().contains("целым числом"));

        HttpResponse<String> blankNickname = postRaw(
                "{\"nickname\":\"   \",\"attempts\":3,\"usedHint\":false}");
        assertEquals(400, blankNickname.statusCode());
        assertTrue(blankNickname.body().contains("Никнейм"));

        HttpResponse<String> controlNickname = postRaw(
                "{\"nickname\":\"Алиса\\nподделка\",\"attempts\":3,\"usedHint\":false}");
        assertEquals(400, controlNickname.statusCode());
        assertTrue(controlNickname.body().contains("управляющие"));

        HttpResponse<String> emptyGet = send(HttpRequest.newBuilder(URI.create(baseUrl() + "/stats"))
                .GET().build());
        assertEquals(200, emptyGet.statusCode());
        assertTrue(emptyGet.headers().firstValue("Content-Type").orElse("").contains("application/json"));
        JsonObject root = JsonParser.parseString(emptyGet.body()).getAsJsonObject();
        assertEquals(0, root.getAsJsonArray("top").size());
        JsonElement player = root.get("player");
        assertTrue(player.isJsonNull());

        HttpResponse<String> wrongMethod = send(HttpRequest.newBuilder(URI.create(baseUrl() + "/stats"))
                .DELETE().build());
        assertEquals(405, wrongMethod.statusCode());
        assertTrue(wrongMethod.headers().firstValue("Allow").orElse("").contains("GET"));
        assertTrue(wrongMethod.body().contains("Метод"));

        HttpResponse<String> missingRoute = send(HttpRequest.newBuilder(URI.create(baseUrl() + "/unknown"))
                .GET().build());
        assertEquals(404, missingRoute.statusCode());

        HttpResponse<String> valid = postRaw(
                "{\"nickname\":\"Борис\",\"attempts\":3,\"usedHint\":true}");
        assertEquals(201, valid.statusCode());
        assertTrue(valid.headers().firstValue("Content-Type").orElse("").contains("application/json"));
        JsonObject saved = JsonParser.parseString(valid.body()).getAsJsonObject();
        assertEquals("Борис", saved.get("nickname").getAsString());
        assertEquals(1, saved.get("wins").getAsInt());
        assertEquals(3, saved.get("bestAttempts").getAsInt());
        assertEquals(1, saved.get("hintsUsed").getAsInt());
    }

    @Test
    void oversizedRequestIsRejectedWithoutParsing() throws Exception {
        HttpResponse<String> response = postRaw("x".repeat(8193));
        assertEquals(413, response.statusCode());
        assertTrue(response.body().contains("\u0441\u043b\u0438\u0448\u043a\u043e\u043c"));
    }

    @Test
    void serverKeepsLoggingAfterHandlingRequestsAndStopsCleanly() throws Exception {
        HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/stats")).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        server.stop();
        server = null;

        log.println("проверка записи после остановки");
        String logText = logBuffer.toString();
        assertTrue(logText.contains("Сервер статистики запущен"));
        assertTrue(logText.contains("Сервер статистики остановлен"));
        assertTrue(logText.contains("проверка записи после остановки"));
    }

    @Test
    void fullConsoleWinSendsResultAndPrintsLeaderboard() throws Exception {
        WordleGame game = new WordleGame(
                new WordleDictionary(Arrays.asList("гонец", "герой", "слово", "арбуз", "тесто")),
                "герой", log, new Random(1));
        BufferedReader in = new BufferedReader(new StringReader("кот\nабвгд\nгонец\nГЕРОЙ\nАлиса\n"));
        StringWriter outBuffer = new StringWriter();
        PrintWriter out = new PrintWriter(outBuffer, true);
        WordleServerClient client = new WordleServerClient(baseUrl(), log);

        Wordle.play(game, in, out, log, client);

        String output = outBuffer.toString();
        assertTrue(output.contains("Результат сохранён на сервере: Алиса, побед: 1."));
        assertTrue(output.contains("Топ-10 игроков по числу побед:"));
        assertTrue(output.contains("1. Алиса — побед: 1, лучший результат: 2 попыт., с подсказками: 0."));
        assertTrue(output.contains(
                "Ваше достижение: Алиса — в топ-10, место: 1, побед: 1, лучший результат: 2 попыт., с подсказками: 0."));
        assertEquals(2, game.getAttempts().size());

        StatisticsResponse saved = new WordleServerClient(baseUrl(), log).getLeaderboard("Алиса");
        assertNotNull(saved.getPlayer());
        assertEquals(1, saved.getPlayer().getWins());
        assertEquals(2, saved.getPlayer().getBestAttempts());
        assertEquals(0, saved.getPlayer().getHintsUsed());
    }
}
