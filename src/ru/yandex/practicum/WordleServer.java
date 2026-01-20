package ru.yandex.practicum;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class WordleServer {

    private static final int PORT = 8080;
    private static final String STATS_FILE = "stats.txt";

    private final Map<String, Integer> statistics;
    private final WordleServerStatisticLoader loader;

    public WordleServer() {
        loader = new WordleServerStatisticLoader(STATS_FILE);
        statistics = loader.load();
    }

    public static void main(String[] args) throws IOException {
        new WordleServer().start();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/result", this::handlePostResult);
        server.createContext("/top", this::handleGetTop);

        server.start();
        System.out.println("WordleServer started on port " + PORT);
    }

    private void handlePostResult(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String body = readBody(exchange);
        String nickname = extractJsonValue(body, "nickname");

        statistics.merge(nickname, 1, Integer::sum);
        loader.save(statistics);

        sendJson(exchange, "{ \"status\": \"ok\" }");
    }

    private void handleGetTop(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        List<Map.Entry<String, Integer>> top =
                statistics.entrySet().stream()
                        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                        .limit(10)
                        .collect(Collectors.toList());

        StringBuilder json = new StringBuilder();
        json.append("{ \"top\": [");

        for (int i = 0; i < top.size(); i++) {
            Map.Entry<String, Integer> e = top.get(i);
            json.append(String.format(
                    "{ \"nickname\": \"%s\", \"wins\": %d }",
                    e.getKey(), e.getValue()
            ));
            if (i < top.size() - 1) {
                json.append(", ");
            }
        }

        json.append("] }");

        sendJson(exchange, json.toString());
    }

    // ---------------------

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void sendJson(HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // очень простой JSON-парсер под конкретный формат
    private String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"";
        int index = json.indexOf(pattern);
        if (index == -1) {
            throw new RuntimeException("Некорректный JSON");
        }

        int start = json.indexOf('"', index + pattern.length() + 1) + 1;
        int end = json.indexOf('"', start);

        return json.substring(start, end);
    }
}
