package ru.yandex.practicum.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.exceptions.StatisticsReadException;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class WordleServerStatisticLoaderTest {
    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadStatistics() {
        Path file = tempDir.resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString());
        loader.addPlayerStatistics("player1", new PlayerStatistics(3, 1));
        loader.addPlayerStatistics("player1", new PlayerStatistics(2, 0));

        // Создаём новый загрузчик, чтобы прочитать из файла
        WordleServerStatisticLoader loader2 = new WordleServerStatisticLoader(file.toString());
        assertEquals(2, loader2.getStatistics().get("player1").size());
        assertEquals(3, loader2.getStatistics().get("player1").get(0).getSteps());
        assertEquals(1, loader2.getStatistics().get("player1").get(0).getHintsCount());
    }

    @Test
    void testLoadStatisticsFromNotExistingFile() {
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader("not_existing_file.json");
        assertTrue(loader.getStatistics().isEmpty());
    }

    @Test
    void testLoadStatisticsFromNotValidJson() throws Exception {
        Path file = tempDir.resolve("invalid.json");
        java.nio.file.Files.writeString(file, "{ invalid json }");
        assertThrows(StatisticsReadException.class,
                () -> new WordleServerStatisticLoader(file.toString()));
    }
}
