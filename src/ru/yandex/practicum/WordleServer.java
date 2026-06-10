package ru.yandex.practicum;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class WordleServer {
    private static final int PORT = 8080;
    private static final String STATISTICS_FILE = "wordle-statistics.json";

    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter("wordle-server.log", StandardCharsets.UTF_8)) {
            WordleServerStatisticLoader statisticLoader = new WordleServerStatisticLoader(STATISTICS_FILE, log);
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            Gson gson = new Gson();
            server.createContext("/wins", new WinsHandler(statisticLoader, gson));
            server.createContext("/leaderboard", new LeaderboardHandler(statisticLoader, gson));
            server.start();
            System.out.println("WordleServer started on http://localhost:" + PORT);
            Thread.currentThread().join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private static class WinsHandler implements HttpHandler {
        private final WordleServerStatisticLoader statisticLoader;
        private final Gson gson;

        private WinsHandler(WordleServerStatisticLoader statisticLoader, Gson gson) {
            this.statisticLoader = statisticLoader;
            this.gson = gson;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"method_not_allowed\"}");
                return;
            }
            try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
                PlayerStatistic statistic = gson.fromJson(reader, PlayerStatistic.class);
                if (statistic == null || statistic.getNickname() == null || statistic.getNickname().trim().isEmpty()) {
                    sendJson(exchange, 400, "{\"error\":\"nickname_required\"}");
                    return;
                }
                statisticLoader.saveWin(statistic);
                sendJson(exchange, 201, "{\"status\":\"ok\"}");
            }
        }
    }

    private static class LeaderboardHandler implements HttpHandler {
        private final WordleServerStatisticLoader statisticLoader;
        private final Gson gson;

        private LeaderboardHandler(WordleServerStatisticLoader statisticLoader, Gson gson) {
            this.statisticLoader = statisticLoader;
            this.gson = gson;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"method_not_allowed\"}");
                return;
            }
            String nickname = getQueryParameter(exchange.getRequestURI().getRawQuery(), "nickname");
            LeaderboardResponse response = statisticLoader.getLeaderboard(nickname);
            sendJson(exchange, 200, gson.toJson(response));
        }
    }

    private static String getQueryParameter(String query, String key) throws IOException {
        if (query == null || query.isEmpty()) {
            return null;
        }
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8.name());
            if (key.equals(name)) {
                return parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8.name()) : "";
            }
        }
        return null;
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }
}
