package ru.yandex.practicum;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class WordleServer {

    private static final int PORT = 8080;
    private static final String STATS_FILE = "stats.json";
    private static final String LOG_FILE = "server.log";

    public static void main(String[] args) {
        PrintWriter log = createLog();
        try {
            WordleServerStatisticLoader statisticLoader = new WordleServerStatisticLoader(STATS_FILE, log);
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            server.createContext("/stats", new StatsHandler(statisticLoader, log));
            server.createContext("/top", new TopHandler(statisticLoader, log));
            server.setExecutor(null);
            server.start();
            log.println("WordleServer запущен на порту " + PORT);
            System.out.println("WordleServer запущен на порту " + PORT + ". Для остановки — Ctrl+C.");
        } catch (IOException | StatisticLoadException e) {
            log.println("Не удалось запустить сервер: " + e);
            System.out.println("Не удалось запустить сервер, подробности в логе.");
            log.close();
        }
    }

    private static PrintWriter createLog() {
        try {
            return new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            System.out.println("Не удалось создать лог-файл сервера, продолжаем без логирования.");
            return new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        }
    }

    private static class StatsHandler implements HttpHandler {
        private final WordleServerStatisticLoader statisticLoader;
        private final PrintWriter log;
        private final Gson gson = new Gson();

        StatsHandler(WordleServerStatisticLoader statisticLoader, PrintWriter log) {
            this.statisticLoader = statisticLoader;
            this.log = log;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Метод не поддерживается");
                return;
            }
            try (Reader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
                GameResult result = gson.fromJson(reader, GameResult.class);
                statisticLoader.recordResult(result);
                sendResponse(exchange, 200, "ok");
            } catch (StatisticLoadException e) {
                log.println("Ошибка обработки статистики: " + e);
                sendResponse(exchange, 500, "Ошибка сервера");
            }
        }
    }

    private static class TopHandler implements HttpHandler {
        private final WordleServerStatisticLoader statisticLoader;

        TopHandler(WordleServerStatisticLoader statisticLoader, PrintWriter log) {
            this.statisticLoader = statisticLoader;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Метод не поддерживается");
                return;
            }
            String nickname = extractQueryParam(exchange.getRequestURI().getQuery(), "nickname");
            List<PlayerRank> top = statisticLoader.getTopWithPlayer(10, nickname);
            sendResponse(exchange, 200, new Gson().toJson(top));
        }
    }

    private static String extractQueryParam(String query, String key) {
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                if (k.equals(key)) {
                    return v;
                }
            }
        }
        return null;
    }

    private static void sendResponse(HttpExchange exchange, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}