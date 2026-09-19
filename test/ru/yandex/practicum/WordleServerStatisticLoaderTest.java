package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleServerStatisticLoaderTest {

    private final PrintWriter log = new PrintWriter(System.out);

    @Test
    void startsEmptyWhenFileDoesNotExist(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString(), log);

        assertTrue(loader.getTop(10).isEmpty());
    }

    @Test
    void recordResultIncrementsWinsAndPersistsToFile(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString(), log);

        loader.recordResult(new GameResult("xnx", 4, false));
        loader.recordResult(new GameResult("xnx", 3, true));
        loader.recordResult(new GameResult("другой", 5, false));

        List<PlayerRank> top = loader.getTop(10);
        assertEquals(2, top.size());
        assertEquals("xnx", top.get(0).getNickname());
        assertEquals(2, top.get(0).getWins());

        // новый загрузчик поверх того же файла должен увидеть сохранённые данные
        WordleServerStatisticLoader reloaded = new WordleServerStatisticLoader(file.toString(), log);
        assertEquals(2, reloaded.getTop(10).get(0).getWins());
    }

    @Test
    void getTopRespectsLimitAndOrder(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString(), log);

        for (int i = 0; i < 3; i++) {
            loader.recordResult(new GameResult("лидер", 4, false));
        }
        loader.recordResult(new GameResult("аутсайдер", 4, false));

        List<PlayerRank> top = loader.getTop(1);
        assertEquals(1, top.size());
        assertEquals("лидер", top.get(0).getNickname());
        assertEquals(3, top.get(0).getWins());
    }

    @Test
    void loadsExistingValidJsonFile(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("stats.json");
        Files.write(file, "{\"a\":2,\"b\":5}".getBytes(StandardCharsets.UTF_8));

        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString(), log);
        List<PlayerRank> top = loader.getTop(10);

        assertEquals("b", top.get(0).getNickname());
        assertEquals(5, top.get(0).getWins());
    }

    @Test
    void getTopWithPlayerAddsPlayerOutsideTopAsExtraEntry(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString(), log);

        for (int i = 0; i < 10; i++) {
            loader.recordResult(new GameResult("лидер" + i, 4, false));
        }
        loader.recordResult(new GameResult("новичок", 4, false));

        List<PlayerRank> topWithPlayer = loader.getTopWithPlayer(10, "новичок");

        assertEquals(11, topWithPlayer.size());
        PlayerRank last = topWithPlayer.get(topWithPlayer.size() - 1);
        assertEquals("новичок", last.getNickname());
        assertEquals(11, last.getRank());
    }

    @Test
    void getTopWithPlayerDoesNotDuplicateWhenAlreadyInTop(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("stats.json");
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(file.toString(), log);

        loader.recordResult(new GameResult("лидер", 4, false));

        List<PlayerRank> topWithPlayer = loader.getTopWithPlayer(10, "лидер");

        assertEquals(1, topWithPlayer.size());
    }
}