package ru.yandex.practicum.server;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * этот класс должен запускаться отдельно и внутри себя запускать веб-сервер для получения и обработки статистики от игровых клиентов
 */
public class WordleServer {
    private static final int PORT = 8080;
    private static final String STAT_FILE = "statistics.json";
    private final HttpServer httpServer;
    private final WordleServerStatisticLoader statistics;

    public WordleServer(String statFile) throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress(PORT), 0);
        statistics = new WordleServerStatisticLoader(statFile);
        httpServer.createContext("/statistics", new StatisticsHandler(statistics));
    }

    public static void main(String[] args) throws IOException {
        WordleServer server = new WordleServer(STAT_FILE);
        server.start();
        System.out.println("HTTP-сервер запущен на " + PORT + " порту!");
    }

    public void start() {
        httpServer.start();
    }

    public void stop() {
        httpServer.stop(0);
    }
}
