package ru.yandex.practicum;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.exception.LogFileCreationException;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/*
 * HTTP-сервер статистики: POST /api/stats, GET /api/top.
 */
public class WordleServer {

    private final WordleServerStatisticLoader statisticLoader;
    private final PrintWriter log;
    private HttpServer httpServer;
    private ExecutorService executor;

    public WordleServer(WordleServerStatisticLoader statisticLoader, PrintWriter log) {
        this.statisticLoader = statisticLoader;
        this.log = log;
    }

    public static void main(String[] args) {
        try (PrintWriter log = Wordle.createLogWriter(WordleConstants.SERVER_LOG_FILE)) {
            try {
                WordleServerStatisticLoader loader =
                        new WordleServerStatisticLoader(WordleConstants.STATISTICS_FILE, log);
                WordleServer server = new WordleServer(loader, log);
                server.start();
            } catch (Exception e) {
                log.println("Ошибка запуска сервера: " + e.getMessage());
                e.printStackTrace(log);
                System.err.println("Ошибка запуска сервера: " + e.getMessage());
            }
        } catch (LogFileCreationException e) {
            System.err.println("Не удалось создать лог-файл: " + e.getMessage());
        }
    }

    public int start() throws IOException {
        return start(WordleConstants.SERVER_PORT);
    }

    public int start(int port) throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress(port), 0);
        httpServer.createContext(WordleConstants.STATS_POST_PATH, new StatsPostHandler());
        httpServer.createContext(WordleConstants.TOP_GET_PATH, new TopGetHandler());
        executor = Executors.newCachedThreadPool(r -> {
            Thread thread = new Thread(r, "wordle-http");
            thread.setDaemon(true);
            return thread;
        });
        httpServer.setExecutor(executor);
        httpServer.start();
        int actualPort = httpServer.getAddress().getPort();
        log.println("WordleServer запущен на порту " + actualPort);
        return actualPort;
    }

    public void stop() {
        if (httpServer != null) {
            httpServer.stop(1);
            httpServer = null;
        }
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            executor = null;
        }
    }

    private void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private final class StatsPostHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            try {
                String body = readRequestBody(exchange);
                String nickname = JsonUtil.extractStringField(body, "nickname");
                int steps = JsonUtil.extractIntField(body, "steps");
                boolean usedHints = JsonUtil.extractBooleanField(body, "usedHints");

                if (nickname == null || nickname.isBlank() || steps <= 0) {
                    sendJson(exchange, 400, "{\"error\":\"Некорректные данные\"}");
                    return;
                }

                statisticLoader.saveWin(nickname, steps, usedHints);
                sendJson(exchange, 200, "{\"status\":\"ok\"}");
                log.println("Сохранена победа игрока: " + nickname);
            } catch (Exception e) {
                log.println("Ошибка POST /api/stats: " + e.getMessage());
                sendJson(exchange, 500, "{\"error\":\"Внутренняя ошибка сервера\"}");
            } finally {
                exchange.close();
            }
        }
    }

    private final class TopGetHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            try {
                String nickname = extractNicknameQuery(exchange.getRequestURI().getQuery());
                List<PlayerRecord> top = statisticLoader.getTopPlayers(WordleConstants.TOP_PLAYERS_LIMIT);

                PlayerRecord requester = null;
                int requesterRank = -1;
                if (nickname != null && !nickname.isBlank()) {
                    requester = statisticLoader.findPlayer(nickname);
                    requesterRank = statisticLoader.getRank(nickname);
                    boolean inTop = top.stream()
                            .anyMatch(player -> player.getNickname().equalsIgnoreCase(nickname.trim()));
                    if (requester == null || inTop) {
                        requester = null;
                    }
                }

                String json = JsonUtil.toTopResponseJson(top, requester, requesterRank);
                sendJson(exchange, 200, json);
            } catch (Exception e) {
                log.println("Ошибка GET /api/top: " + e.getMessage());
                sendJson(exchange, 500, "{\"error\":\"Внутренняя ошибка сервера\"}");
            } finally {
                exchange.close();
            }
        }

        private String extractNicknameQuery(String query) {
            if (query == null || query.isBlank()) {
                return null;
            }
            for (String part : query.split("&")) {
                if (part.startsWith("nickname=")) {
                    return java.net.URLDecoder.decode(
                            part.substring("nickname=".length()), StandardCharsets.UTF_8);
                }
            }
            return null;
        }
    }
}
