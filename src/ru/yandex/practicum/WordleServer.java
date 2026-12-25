package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Автономный HTTP-сервер статистики Wordle с маршрутом /stats.
 */
public class WordleServer {

    public static final int DEFAULT_PORT = 8080;
    public static final String DEFAULT_STATS_FILE = "stats.json";
    private static final int MAX_REQUEST_BODY_BYTES = 8192;

    private final HttpServer server;
    private final ExecutorService executor;
    private final WordleStatisticsService service;
    private final PrintWriter log;
    private final Gson gson = new GsonBuilder().serializeNulls().create();

    public WordleServer(int port, Path statsFile, PrintWriter log) throws IOException, StatisticStorageException {
        this.log = Objects.requireNonNull(log, "log");
        Objects.requireNonNull(statsFile, "statsFile");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(statsFile, log);
        this.service = new WordleStatisticsService(loader, log);
        // Таймауты задаются до создания HttpServer: иначе неполный запрос навсегда занимает поток пула.
        System.setProperty("sun.net.httpserver.maxReqTime", "15");
        System.setProperty("sun.net.httpserver.maxRspTime", "15");
        this.server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 0);
        this.executor = Executors.newFixedThreadPool(4);
        this.server.setExecutor(executor);
        this.server.createContext("/", this::handleRequest);
    }

    public void start() {
        server.start();
        log.println("Сервер статистики запущен: http://127.0.0.1:" + getPort());
    }

    public void stop() {
        server.stop(0);
        executor.shutdownNow();
        try {
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                log.println("Пул обработчиков сервера не завершился за отведённое время");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.println("Сервер статистики остановлен");
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    private void handleRequest(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if (!"/stats".equals(path)) {
                sendError(exchange, HttpURLConnection.HTTP_NOT_FOUND, "Маршрут не найден");
                return;
            }
            String method = exchange.getRequestMethod();
            if ("POST".equalsIgnoreCase(method)) {
                handlePost(exchange);
            } else if ("GET".equalsIgnoreCase(method)) {
                handleGet(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                sendError(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Метод не поддерживается");
            }
        } catch (JsonParseException | IllegalArgumentException e) {
            log.println("Некорректный запрос к /stats: " + e.getMessage());
            sendError(exchange, HttpURLConnection.HTTP_BAD_REQUEST,
                    e.getMessage() == null ? "Некорректный запрос" : e.getMessage());
        } catch (StatisticStorageException e) {
            log.println("Ошибка хранилища статистики: " + e.getMessage());
            e.printStackTrace(log);
            sendError(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Не удалось сохранить или загрузить статистику");
        } catch (IOException e) {
            log.println("Обрыв соединения при обработке /stats: " + e.getMessage());
        } catch (RuntimeException e) {
            log.println("Внутренняя ошибка сервера статистики: " + e.getMessage());
            e.printStackTrace(log);
            sendError(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Внутренняя ошибка сервера");
        } finally {
            exchange.close();
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException, StatisticStorageException {
        String body = readRequestBody(exchange);
        if (body == null) {
            return;
        }
        JsonElement parsed = JsonParser.parseString(body);
        if (!parsed.isJsonObject()) {
            throw new IllegalArgumentException("Тело запроса должно быть JSON-объектом");
        }
        JsonObject json = parsed.getAsJsonObject();
        String nickname = requiredString(json, "nickname");
        int attempts = requiredInt(json, "attempts");
        boolean usedHint = requiredBoolean(json, "usedHint");
        PlayerResult result = new PlayerResult(nickname, attempts, usedHint);
        PlayerStats saved = service.recordWin(result);
        sendJson(exchange, HttpURLConnection.HTTP_CREATED, saved);
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        String nickname = getQueryParameter(exchange.getRequestURI().getRawQuery(), "nickname");
        StatisticsResponse response = service.getLeaderboard(nickname);
        sendJson(exchange, HttpURLConnection.HTTP_OK, response);
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readNBytes(MAX_REQUEST_BODY_BYTES + 1);
        if (bytes.length > MAX_REQUEST_BODY_BYTES) {
            sendError(exchange, 413, "Тело запроса слишком большое");
            return null;
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static String requiredString(JsonObject json, String fieldName) {
        JsonElement element = json.get(fieldName);
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()
                || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть строкой");
        }
        return element.getAsString();
    }

    private static int requiredInt(JsonObject json, String fieldName) {
        JsonElement element = json.get(fieldName);
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()
                || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть целым числом");
        }
        try {
            return element.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть целым числом");
        }
    }

    private static boolean requiredBoolean(JsonObject json, String fieldName) {
        JsonElement element = json.get(fieldName);
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()
                || !element.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть логическим значением");
        }
        return element.getAsBoolean();
    }

    private static String getQueryParameter(String rawQuery, String requestedName) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int separator = pair.indexOf('=');
            String rawKey = separator >= 0 ? pair.substring(0, separator) : pair;
            String key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8);
            if (requestedName.equals(key)) {
                return separator >= 0 ? URLDecoder.decode(pair.substring(separator + 1), StandardCharsets.UTF_8) : "";
            }
        }
        return null;
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        sendJson(exchange, status, error);
    }

    private void sendJson(HttpExchange exchange, int status, Object payload) throws IOException {
        byte[] body = gson.toJson(payload).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream responseBody = exchange.getResponseBody()) {
            responseBody.write(body);
        }
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        Path statsFile = Path.of(DEFAULT_STATS_FILE);
        try {
            if (args.length > 0) {
                port = parsePort(args[0]);
            }
            if (args.length > 1) {
                statsFile = Path.of(args[1]);
            }
        } catch (RuntimeException e) {
            System.err.println("Некорректные аргументы: " + e.getMessage());
            return;
        }
        try (PrintWriter log = WordleLog.open("wordle-server.log")) {
            try {
                WordleServer server = new WordleServer(port, statsFile, log);
                server.start();
                System.out.println("Сервер статистики Wordle запущен: http://127.0.0.1:" + server.getPort());
                // main не возвращается, пока сервер работает: иначе try-with-resources закроет его лог.
                new CountDownLatch(1).await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.println("Работа сервера прервана");
            } catch (IOException | StatisticStorageException | RuntimeException e) {
                log.println("Ошибка запуска сервера: " + e.getMessage());
                e.printStackTrace(log);
                System.err.println("Не удалось запустить сервер статистики: " + e.getMessage());
            }
        } catch (LogFileException e) {
            System.err.println("Не удалось открыть лог-файл сервера: " + e.getMessage());
        }
    }

    private static int parsePort(String rawPort) {
        try {
            int port = Integer.parseInt(rawPort);
            if (port < 0 || port > 65535) {
                throw new IllegalArgumentException("Порт должен быть от 0 до 65535");
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Порт должен быть целым числом");
        }
    }
}
