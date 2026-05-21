package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WordleServerStatisticLoaderTest {

    private PrintWriter log;
    private Path statsFile;

    @BeforeEach
    void setUp() throws Exception {
        log = new PrintWriter(System.out, true);
        statsFile = Files.createTempFile("wordle-stats", ".json");
        Files.deleteIfExists(statsFile);
    }

    @Test
    void saveWinPersistsBetweenLoads() throws Exception {
        WordleServerStatisticLoader loader =
                new WordleServerStatisticLoader(statsFile.toString(), log);
        loader.saveWin("Player1", 3, false);
        loader.saveWin("Player1", 2, true);

        WordleServerStatisticLoader reloaded =
                new WordleServerStatisticLoader(statsFile.toString(), log);
        PlayerRecord player = reloaded.findPlayer("player1");
        assertNotNull(player);
        assertEquals(2, player.getWins());
        assertEquals(2, player.getLastSteps());
        assertTrue(player.isLastUsedHints());
    }

    @Test
    void topPlayersSortedByWins() throws Exception {
        WordleServerStatisticLoader loader =
                new WordleServerStatisticLoader(statsFile.toString(), log);
        loader.saveWin("alice", 4, false);
        loader.saveWin("bob", 3, false);
        loader.saveWin("alice", 2, false);

        var top = loader.getTopPlayers(10);
        assertEquals("alice", top.getFirst().getNickname());
        assertEquals(2, top.getFirst().getWins());
    }

    @Test
    void getRankReturnsPosition() throws Exception {
        WordleServerStatisticLoader loader =
                new WordleServerStatisticLoader(statsFile.toString(), log);
        loader.saveWin("first", 1, false);
        loader.saveWin("second", 1, false);
        loader.saveWin("third", 1, false);
        loader.saveWin("third", 2, false);

        assertEquals(1, loader.getRank("third"));
        assertEquals(2, loader.findPlayer("third").getWins());
        assertTrue(loader.getRank("first") > 1);
        assertTrue(loader.getRank("second") > 1);
    }

    @Test
    void topJsonContainsRequesterOutsideTop() throws Exception {
        WordleServerStatisticLoader loader =
                new WordleServerStatisticLoader(statsFile.toString(), log);
        for (int i = 0; i < 12; i++) {
            loader.saveWin("player" + i, 1, false);
        }
        loader.saveWin("outsider", 1, false);

        String json = JsonUtil.toTopResponseJson(
                loader.getTopPlayers(WordleConstants.TOP_PLAYERS_LIMIT),
                loader.findPlayer("outsider"),
                loader.getRank("outsider"));

        assertTrue(json.contains("\"requester\""));
        assertTrue(json.contains("outsider"));
    }
}
