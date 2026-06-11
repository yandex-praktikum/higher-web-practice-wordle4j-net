package ru.yandex.practicum;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.models.PlayerHistory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * этот класс должен запускаться отдельно и внутри себя запускать веб-сервер для получения и обработки статистики от игровых клиентов
 */
public class WordleServer {
    private static final int PORT = 8080;
    private static final WordleServerStatisticLoader statisticLoader = new WordleServerStatisticLoader();

    public static void main(String[] args) {
        try {

            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            server.createContext("/stats", new StatsHandler());
            server.setExecutor(null);
            server.start();
            System.out.println("Статистический сервер Wordle запущен на порту " + PORT);
        } catch (IOException e) {
            System.out.println("Не удалось запустить веб-сервер: " + e.getMessage());
        }
    }

    static class StatsHandler implements HttpHandler {

        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();

            if ("POST".equals(method)) {
                handlePostRequest(exchange);
            } else if ("GET".equals(method)) {
                handleGetRequest(exchange);
            } else {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        }

        private void handlePostRequest(HttpExchange exchange) throws IOException {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {

                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                String json = sb.toString();

                String nickname = extractJsonValue(json, "nickname");
                int steps = Integer.parseInt(extractJsonValue(json, "totalSteps"));
                boolean usedHelp = Boolean.parseBoolean(extractJsonValue(json, "usedHints"));

                if (!nickname.isEmpty()) {
                    statisticLoader.saveResult(nickname, steps, usedHelp);

                    WordleErrorHandler.sendResponse(exchange, 200, "{\"status\":\"success\"}");
                } else {
                    WordleErrorHandler.handleBadRequest(exchange, new IllegalArgumentException("Некорректные данные или пустой никнейм"));
                }
            } catch (Exception e) {
                WordleErrorHandler.handleServerError(exchange, e);
            }
        }

        private void handleGetRequest(HttpExchange exchange) throws IOException {

           try {
               List<PlayerHistory> allStats = statisticLoader.loadAllStats();

                allStats.sort((p1, p2) -> Integer.compare(p2.getWinsCount(), p1.getWinsCount()));

                StringBuilder jsonBuilder = new StringBuilder();
                jsonBuilder.append("[\n");

                int limit = Math.min(allStats.size(), 10);
                for (int i = 0; i < limit; i++) {
                    PlayerHistory p = allStats.get(i);
                    jsonBuilder.append(String.format("  {\"nickname\":\"%s\",\"winsCount\":%d}",
                            p.getName(), p.getWinsCount()));
                    if (i < limit - 1) {
                        jsonBuilder.append(",\n");
                    }
                }
                jsonBuilder.append("\n]");

                WordleErrorHandler.sendResponse(exchange, 200, jsonBuilder.toString());
           }  catch (Exception e) {
               WordleErrorHandler.handleServerError(exchange, e);
           }
        }

        private String extractJsonValue(String json, String key) {
            int keyIdx = json.indexOf("\"" + key + "\"");
            if (keyIdx == -1) return "0";
            int colonIdx = json.indexOf(":", keyIdx);
            int start = colonIdx + 1;
            while (Character.isWhitespace(json.charAt(start))) start++;

            if (json.charAt(start) == '"') {
                int end = json.indexOf("\"", start + 1);
                return json.substring(start + 1, end);
            } else {
                int end = start;
                while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == 't' || json.charAt(end) == 'f' || json.charAt(end) == 'r' || json.charAt(end) == 'u' || json.charAt(end) == 'e' || json.charAt(end) == 'a' || json.charAt(end) == 'l' || json.charAt(end) == 's')) {
                    end++;
                }
                return json.substring(start, end).trim();
            }
        }
    }
}
