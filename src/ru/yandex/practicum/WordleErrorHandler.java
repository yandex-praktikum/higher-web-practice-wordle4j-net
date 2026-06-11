package ru.yandex.practicum;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class WordleErrorHandler {

    public static void handleBadRequest(HttpExchange exchange, Exception e) {
        try {
            String response = String.format("{\"error\":\"Ошибка валидации\", \"message\":\"%s\"}", e.getMessage());
            sendResponse(exchange, 400, response);
        } catch (IOException ioException) {
            exchange.close();
        }
    }

    public static void handleServerError(HttpExchange exchange, Exception e) {
        try {
            String response = String.format("{\"error\":\"Произошла непредвиденная ошибка\", \"message\":\"%s\"}", e.getMessage());
            sendResponse(exchange, 500, response);
        } catch (IOException ioException) {
            exchange.close();
        }
    }

    public static void sendResponse(HttpExchange exchange, int statusCode, String responseText) throws IOException {
        try {
            byte[] bytes = responseText.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        } finally {
            exchange.close();
        }
    }
}

