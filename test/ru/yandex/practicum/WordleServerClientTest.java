package ru.yandex.practicum;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleServerClientTest {

    private HttpServer server;
    private StringWriter logBuffer;

    @BeforeEach
    void startFakeServer() throws Exception {
        logBuffer = new StringWriter();
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        server.createContext("/stats", this::handle);
        server.start();
    }

    @AfterEach
    void stopFakeServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        String body;
        int status;
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            status = 201;
            body = "{\"nickname\":\"Алиса\",\"wins\":0,\"bestAttempts\":0,\"hintsUsed\":0}";
        } else {
            status = 200;
            body = "{\"top\":[null]}";
        }
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    @Test
    void invalidServerPayloadsBecomeIOException() {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        WordleServerClient client = new WordleServerClient(baseUrl, new PrintWriter(logBuffer, true));

        IOException saveError = assertThrows(IOException.class,
                () -> client.sendResult(new PlayerResult("Алиса", 3, false)));
        assertTrue(saveError.getMessage().contains("некорректный результат"));
        IOException rankingError = assertThrows(IOException.class, () -> client.getLeaderboard("Алиса"));
        assertTrue(rankingError.getMessage().contains("некорректные данные рейтинга"));
    }
}
