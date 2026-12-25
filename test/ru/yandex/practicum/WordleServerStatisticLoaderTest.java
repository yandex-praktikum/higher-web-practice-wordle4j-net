package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleServerStatisticLoaderTest {

    @TempDir
    Path tempDir;

    private StringWriter logBuffer;
    private PrintWriter log;

    @BeforeEach
    void setUpLog() {
        logBuffer = new StringWriter();
        log = new PrintWriter(logBuffer, true);
    }

    @Test
    void missingStatisticsFileLoadsAsEmptyAndIsLogged() throws Exception {
        WordleServerStatisticLoader loader =
                new WordleServerStatisticLoader(tempDir.resolve("missing.json"), log);

        assertTrue(loader.loadStatistics().isEmpty());
        assertTrue(logBuffer.toString().contains("ещё не создан"));
    }

    @Test
    void savesNestedFileAtomicallyAndLoadsItBackAsUtf8Json() throws Exception {
        Path file = tempDir.resolve("nested").resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file, log);
        List<PlayerStats> original = List.of(
                new PlayerStats("Алиса", 2, 3, 1),
                new PlayerStats("Борис", 1, 5, 0)
        );

        loader.saveStatistics(original);

        assertTrue(Files.isRegularFile(file));
        assertFalse(Files.exists(file.resolveSibling("stats.json.tmp")));
        String rawJson = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(rawJson.contains("Алиса"));
        List<PlayerStats> loaded = new WordleServerStatisticLoader(file, log).loadStatistics();
        assertEquals(2, loaded.size());
        assertEquals("Алиса", loaded.get(0).getNickname());
        assertEquals(2, loaded.get(0).getWins());
        assertEquals(3, loaded.get(0).getBestAttempts());
        assertEquals(1, loaded.get(0).getHintsUsed());
        assertEquals("Борис", loaded.get(1).getNickname());
        assertTrue(logBuffer.toString().contains("Статистика сохранена"));
    }

    @Test
    void emptyStatisticsFileLoadsAsEmptyList() throws Exception {
        Path file = tempDir.resolve("empty.json");
        Files.createFile(file);
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file, log);
        assertTrue(loader.loadStatistics().isEmpty());
    }

    @Test
    void leadingBomBeforeStatisticsJsonIsAccepted() throws Exception {
        Path file = tempDir.resolve("bom-stats.json");
        Files.writeString(file,
                "\uFEFF[{\"nickname\":\"Алиса\",\"wins\":1,\"bestAttempts\":3,\"hintsUsed\":0}]",
                StandardCharsets.UTF_8);
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file, log);

        List<PlayerStats> loaded = loader.loadStatistics();

        assertEquals(1, loaded.size());
        assertEquals("Алиса", loaded.get(0).getNickname());
    }

    @Test
    void malformedUtf8ProducesStatisticStorageException() throws Exception {
        Path file = tempDir.resolve("broken-utf8.json");
        Files.write(file, new byte[]{(byte) 0xFF, (byte) 0xC3, (byte) 0x28});
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file, log);

        assertThrows(StatisticStorageException.class, loader::loadStatistics);
    }

    @Test
    void corruptedJsonProducesStatisticStorageException() throws Exception {
        Path file = tempDir.resolve("corrupted.json");
        Files.writeString(file, "[{bad", StandardCharsets.UTF_8);
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file, log);
        StatisticStorageException exception =
                assertThrows(StatisticStorageException.class, loader::loadStatistics);
        assertTrue(exception.getMessage().contains("повреждён"));
    }

    @Test
    void invalidStoredPlayerProducesStatisticStorageException() throws Exception {
        Path file = tempDir.resolve("invalid-stats.json");
        Files.writeString(file,
                "[{\"nickname\":\"X\",\"wins\":0,\"bestAttempts\":0,\"hintsUsed\":0}]",
                StandardCharsets.UTF_8);
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file, log);
        StatisticStorageException exception =
                assertThrows(StatisticStorageException.class, loader::loadStatistics);
        assertTrue(exception.getMessage().contains("некорректные данные"));
    }

    @Test
    void directoryInsteadOfFileProducesStatisticStorageException() throws Exception {
        Path directory = Files.createDirectory(tempDir.resolve("stats-dir"));
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(directory, log);
        assertThrows(StatisticStorageException.class, loader::loadStatistics);
    }

    @Test
    void saveRejectsNullCollection() {
        WordleServerStatisticLoader loader =
                new WordleServerStatisticLoader(tempDir.resolve("stats.json"), log);
        assertThrows(StatisticStorageException.class, () -> loader.saveStatistics(null));
    }

    @Test
    void saveRejectsInvalidPlayer() {
        WordleServerStatisticLoader loader =
                new WordleServerStatisticLoader(tempDir.resolve("stats.json"), log);
        List<PlayerStats> invalid = List.of(new PlayerStats("X", 0, 0, 0));
        assertThrows(StatisticStorageException.class, () -> loader.saveStatistics(invalid));
    }
}
