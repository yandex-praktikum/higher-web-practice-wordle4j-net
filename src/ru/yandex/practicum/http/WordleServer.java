package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.yandex.practicum.model.GameResult;
import ru.yandex.practicum.model.PlayerStats;
import ru.yandex.practicum.repository.JsonStatRepository;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;

public class WordleServer {
    private static final int PORT = 8080;
    private final JsonStatRepository repository = new JsonStatRepository();
    private final ObjectMapper mapper = new ObjectMapper();

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/stats", new PostHandler());
        server.createContext("/top", new GetHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Cервер запущен");
    }

    private class PostHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes());
                GameResult result = mapper.readValue(body, GameResult.class);
                repository.addResult(result);
                String response = "OK";
                exchange.sendResponseHeaders(200, response.getBytes().length);
                exchange.getResponseBody().write(response.getBytes());
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
            exchange.close();
        }
    }

    private class GetHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            List<PlayerStats> top = repository.getTop10();
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(top);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, json.getBytes().length);
            exchange.getResponseBody().write(json.getBytes());
            exchange.close();
        }
    }

    public static void main(String[] args) throws IOException {
        new WordleServer().start();
    }
}