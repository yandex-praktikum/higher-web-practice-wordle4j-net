package ru.yandex.practicum;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordleServerTest {

    private PrintWriter log;
    private Path statsFile;
    private WordleServerStatisticLoader statisticLoader;
    private WordleServer server;
    private int port;

    @BeforeEach
    void setUp() throws Exception {
        log = new PrintWriter(new StringWriter(), true);
        statsFile = Files.createTempFile("wordle-server-test", ".json");
        Files.deleteIfExists(statsFile);
        statisticLoader = new WordleServerStatisticLoader(statsFile.toString(), log);
        server = new WordleServer(statisticLoader, log);
        port = server.start(0);
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop();
        }
        if (log != null) {
            log.close();
        }
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void postAndGetTopViaHttpClient() throws Exception {
        WordleHttpClient client = new WordleHttpClient(log, "localhost", port);
        client.submitWin("tester", 3, true);
        client.submitWin("tester", 2, false);

        String json = client.fetchTop("tester");
        List<TopPlayerEntry> entries = JsonUtil.parseTopResponse(json);

        assertFalse(entries.isEmpty());
        assertTrue(entries.stream().anyMatch(e -> "tester".equals(e.getNickname())));
        TopPlayerEntry tester = entries.stream()
                .filter(e -> "tester".equals(e.getNickname()))
                .findFirst()
                .orElseThrow();
        assertEquals(2, tester.getWins());
    }
}
