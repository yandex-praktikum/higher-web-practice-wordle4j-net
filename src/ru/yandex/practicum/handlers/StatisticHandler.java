package ru.yandex.practicum.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.yandex.practicum.WordleServerStatisticLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class StatisticHandler implements HttpHandler {

    private final WordleServerStatisticLoader loader;
    private final Gson gson;

    public StatisticHandler(WordleServerStatisticLoader loader, Gson gson) {
        this.loader = loader;
        this.gson = gson;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (exchange.getRequestMethod().equals("GET")) {
            handleGetStatistic(exchange);
            return;
        } else if (exchange.getRequestMethod().equals("POST")) {
            handleCreateStatistic(exchange);
            return;
        }
        sendNotFound(exchange);
    }

    private void handleCreateStatistic(HttpExchange exchange) throws IOException {
        Optional<Statistic> optionalStatistic = parseStatistic(exchange.getRequestBody());
        try {
            loader.addStatistic(optionalStatistic.get());
            exchange.sendResponseHeaders(201, 0);
            exchange.close();
        } catch (Exception exception) {
            exchange.sendResponseHeaders(406, 0);
            exchange.close();
        }
    }

    private void handleGetStatistic(HttpExchange exchange) throws IOException {
        String json = gson.toJson(loader.getStatistics());
        byte[] resp = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json;charset=utf-8");
        exchange.sendResponseHeaders(200, resp.length);
        exchange.getResponseBody().write(resp);
        exchange.close();
    }

    private Optional<Statistic> parseStatistic(InputStream requestBody) throws IOException {
        byte[] bytes = requestBody.readAllBytes();
        String body = new String(bytes, StandardCharsets.UTF_8);
        if (body.isEmpty())
            return Optional.empty();
        return Optional.of(gson.fromJson(body, Statistic.class));

    }

    private void sendNotFound(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(404, 0);
        exchange.close();
    }
}
