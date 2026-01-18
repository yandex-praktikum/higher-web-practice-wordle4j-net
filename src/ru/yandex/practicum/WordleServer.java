package ru.yandex.practicum;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.handlers.StatisticHandler;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * этот класс должен запускаться отдельно и внутри себя запускать веб-сервер для получения и обработки статистики от игровых клиентов
 */
public class WordleServer {
    private static final int PORT = 8080;
    public static final String STATISTICS_JSON = "statistics.json";

    private final HttpServer httpServer;

    private static final Gson gson = new Gson();

    public WordleServer(WordleServerStatisticLoader wordleServerStatisticLoader) throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress(PORT), 0);

        httpServer.createContext("/statistic", new StatisticHandler(wordleServerStatisticLoader, gson));
    }

    public static void main(String[] args) throws IOException {
        Path file = Paths.get(STATISTICS_JSON);
        WordleServerStatisticLoader wordleServerStatisticLoader = new WordleServerStatisticLoader(file, gson);

        WordleServer httpTaskServer = new WordleServer(wordleServerStatisticLoader);
        httpTaskServer.start();
    }

    public void start() {
        httpServer.start();
    }

    public void stop() {
        httpServer.stop(1);
    }

    public static Gson getGson() {
        return gson;
    }
}
