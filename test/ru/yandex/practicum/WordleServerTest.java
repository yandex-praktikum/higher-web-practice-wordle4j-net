package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.handlers.Statistic;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WordleServerTest {
    WordleServerStatisticLoader manager;
    WordleServer wordleServer;
    Gson gson = WordleServer.getGson();
    @BeforeEach
    public void setUp() throws IOException {
        File file = File.createTempFile("statistic", ".txt");
        manager = new WordleServerStatisticLoader(file.toPath(), gson);
        wordleServer = new WordleServer(manager);
        wordleServer.start();
    }

    @AfterEach
    public void shutDown() {
        wordleServer.stop();
    }

    @Test
    public void testAddStatistic() throws IOException, InterruptedException {
        Statistic statistic1 = new Statistic("nick", 5, true);
        String statisticJson = gson.toJson(statistic1);

        HttpClient client = HttpClient.newHttpClient();
        URI url = URI.create("http://localhost:8080/statistic");
        HttpRequest request = HttpRequest.newBuilder().uri(url).POST(HttpRequest.BodyPublishers.ofString(statisticJson)).build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response.statusCode());

        assertEquals(1, manager.getStatistics().size());
    }
    @Test
    public void testAddCreatedStatistic() throws IOException, InterruptedException {
        Statistic statistic1 = new Statistic("nick", 5, true);
        String statisticJson = gson.toJson(statistic1);

        manager.addStatistic(statistic1);

        HttpClient client = HttpClient.newHttpClient();
        URI url = URI.create("http://localhost:8080/statistic");
        HttpRequest request = HttpRequest.newBuilder().uri(url).POST(HttpRequest.BodyPublishers.ofString(statisticJson)).build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response.statusCode());

        assertEquals(1, manager.getStatistics().size());
        assertEquals(2, manager.getStatistics().getFirst().getAttempts());
    }

    @Test
    public void testGetStatistics() throws IOException, InterruptedException {
        Statistic statistic1 = new Statistic("nick", 5, true, 7);
        Statistic statistic2 = new Statistic("nick1", 5, true, 8);
        manager.addStatistic(statistic1);
        manager.addStatistic(statistic2);

        HttpClient client = HttpClient.newHttpClient();
        URI url = URI.create("http://localhost:8080/statistic");
        HttpRequest request = HttpRequest.newBuilder().uri(url).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());

        List<Statistic> statistics = gson.fromJson(response.body(), new StatisticListTypeToken().getType());
        assertEquals(2, statistics.size());
    }

    @Test
    public void testGetEmptyStatistics() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        URI url = URI.create("http://localhost:8080/statistic");
        HttpRequest request = HttpRequest.newBuilder().uri(url).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());

        List<Statistic> statistics = gson.fromJson(response.body(), new StatisticListTypeToken().getType());
        assertEquals(0, statistics.size());
    }

    class StatisticListTypeToken extends TypeToken<List<Statistic>> {

    }
}
