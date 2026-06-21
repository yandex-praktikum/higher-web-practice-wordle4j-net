package ru.yandex.practicum.server;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
public class StatisticsHandler implements HttpHandler {
    private static final int STATUS_CODE_200 = 200;
    private static final int STATUS_CODE_201 = 201;
    private static final int STATUS_CODE_400 = 400;
    private static final int STATUS_CODE_404 = 404;

    private static final int TOP_COUNT = 10;
    private static final String QUERY_STRING_NICKNAME = "nickname";

    enum Endpoint {
        GET_STATISTICS,
        POST_STATISTICS,
        UNKNOWN
    }

    private final WordleServerStatisticLoader statistics;
    private final Gson gson;

    public StatisticsHandler(WordleServerStatisticLoader statistics) {
        this.statistics = statistics;
        this.gson = statistics.getGson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Endpoint endpoint = getEndpoint(exchange.getRequestURI().getPath(), exchange.getRequestMethod());
        switch (endpoint) {
            case GET_STATISTICS: {
                handleGetStatistics(exchange);
                break;
            }
            case POST_STATISTICS: {
                handlePostStatistics(exchange);
                break;
            }
            default:
                sendSimpleMessage(exchange, "Такого эндпоинта не существует", STATUS_CODE_404);
        }
    }

    private void handleGetStatistics(HttpExchange exchange) throws IOException {
        log.info("Запрос на формирование Топ-10 игроков");
        Map<String, String> params = parseQueryString(exchange);
        if (!params.containsKey(QUERY_STRING_NICKNAME)) {
            sendSimpleMessage(exchange, "Отсутствует никнейм пользователя", STATUS_CODE_400);
        }
        String nickname = params.get(QUERY_STRING_NICKNAME);
        List<Map.Entry<String, Integer>> topPlayers = statistics.getStatistics().entrySet().stream()
                .sorted(Map.Entry.<String, List<PlayerStatistics>>comparingByValue(
                        Comparator.comparingInt(List::size)).reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(e -> Map.entry(e.getKey(), e.getValue().size()))
                .toList();
        boolean isInTop = false;
        List<TopPlayerView> topPlayerViewList = new ArrayList<>();
        for (int i = 0; i < topPlayers.size(); ++i) {
            Map.Entry<String, Integer> stat = topPlayers.get(i);
            TopPlayerView player = new TopPlayerView(i + 1, stat.getKey(), stat.getValue());
            if (i < TOP_COUNT) {
                if (player.getNickname().equals(nickname)) {
                    isInTop = true;
                }
                topPlayerViewList.add(player);
            } else if (isInTop) {
                break;
            } else if (player.getNickname().equals(nickname)) {
                topPlayerViewList.add(player);
                break;
            }
        }
        String response = gson.toJson(topPlayerViewList);
        sendJson(exchange, response);
    }

    private void handlePostStatistics(HttpExchange exchange) throws IOException {
        log.info("Запрос на добавление статистики");
        Map<String, String> params = parseQueryString(exchange);
        if (!params.containsKey(QUERY_STRING_NICKNAME)) {
            sendSimpleMessage(exchange, "Отсутствует никнейм пользователя", STATUS_CODE_400);
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        PlayerStatistics stat = gson.fromJson(body, PlayerStatistics.class);
        statistics.addPlayerStatistics(params.get(QUERY_STRING_NICKNAME), stat);
        sendSimpleMessage(exchange, "Результат игры успешно добавлен в статистику", STATUS_CODE_201);
    }

    private Endpoint getEndpoint(String requestPath, String requestMethod) {
        String[] pathParts = requestPath.split("/");

        if (pathParts.length == 2 && pathParts[1].equals("statistics")) {
            if (requestMethod.equals("GET")) {
                return Endpoint.GET_STATISTICS;
            }
            if (requestMethod.equals("POST")) {
                return Endpoint.POST_STATISTICS;
            }
        }
        return Endpoint.UNKNOWN;
    }

    private void sendSimpleMessage(HttpExchange exchange, String responseString, int statusCode) throws IOException {
        exchange.sendResponseHeaders(statusCode, 0);
        exchange.getResponseBody().write(responseString.getBytes(StandardCharsets.UTF_8));
        exchange.close();
    }

    private void sendJson(HttpExchange exchange, String responseString) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json;charset=utf-8");
        sendSimpleMessage(exchange, responseString, STATUS_CODE_200);
    }

    // Парсинг параметров строки запроса
    private Map<String, String> parseQueryString(HttpExchange exchange) {
        Map<String, String> params = new HashMap<>();
        String query = exchange.getRequestURI().getQuery();
        if (query == null) {
            return params;
        }
        String[] splitParams = query.split("&");
        for (String param : splitParams) {
            String[] pair = param.split("=");
            String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
            String value = pair.length > 1 ? URLDecoder.decode(pair[1], StandardCharsets.UTF_8) : "";
            params.put(key, value);
        }
        return params;
    }
}
