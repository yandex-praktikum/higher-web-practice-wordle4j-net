package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {

    @Test
    void printTopParsesJsonWithoutErrors() {
        String json = JsonUtil.toTopResponseJson(
                java.util.List.of(new PlayerRecord("alice", 3, 2, false)),
                new PlayerRecord("bob", 1, 4, true),
                15
        );
        assertDoesNotThrow(() -> Wordle.printTop(json));
    }

    @Test
    void createLogWriterCreatesFile() throws Exception {
        java.nio.file.Path temp = java.nio.file.Files.createTempFile("wordle-log-test", ".log");
        java.nio.file.Files.deleteIfExists(temp);
        try (java.io.PrintWriter log = Wordle.createLogWriter(temp.toString())) {
            log.println("test");
        }
        assertTrue(java.nio.file.Files.exists(temp));
        java.nio.file.Files.deleteIfExists(temp);
    }
}
