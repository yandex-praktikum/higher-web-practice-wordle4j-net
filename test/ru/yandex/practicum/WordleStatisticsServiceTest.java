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
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Автор: D.Belousov (Ckomopox80).
 */
class WordleStatisticsServiceTest {

    @TempDir
    Path tempDir;

    private PrintWriter log;

    @BeforeEach
    void setUpLog() {
        log = new PrintWriter(new StringWriter(), true);
    }

    private WordleStatisticsService newService(Path file) throws Exception {
        return new WordleStatisticsService(new WordleServerStatisticLoader(file, log), log);
    }

    @Test
    void repeatedWinsAggregateAndSurviveServiceRestart() throws Exception {
        Path file = tempDir.resolve("stats.json");
        WordleStatisticsService service = newService(file);

        PlayerStats first = service.recordWin(new PlayerResult("  Алиса  ", 4, true));
        assertEquals("Алиса", first.getNickname());
        assertEquals(1, first.getWins());
        assertEquals(4, first.getBestAttempts());
        assertEquals(1, first.getHintsUsed());

        PlayerStats second = service.recordWin(new PlayerResult("Алиса", 2, false));
        assertEquals(2, second.getWins());
        assertEquals(2, second.getBestAttempts());
        assertEquals(1, second.getHintsUsed());

        service.recordWin(new PlayerResult("Алиса", 5, true));

        WordleStatisticsService reloaded = newService(file);
        StatisticsResponse response = reloaded.getLeaderboard("Алиса");
        assertNotNull(response.getPlayer());
        assertEquals("Алиса", response.getPlayer().getNickname());
        assertEquals(3, response.getPlayer().getWins());
        assertEquals(2, response.getPlayer().getBestAttempts());
        assertEquals(2, response.getPlayer().getHintsUsed());
        assertEquals(1, response.getPlayer().getRank());
        assertTrue(response.getPlayer().isInTop());
        assertEquals(1, response.getTop().size());
    }

    @Test
    void rankingUsesWinsThenBestAttemptsThenNickname() throws Exception {
        WordleStatisticsService service = newService(tempDir.resolve("ranking.json"));
        service.recordWin(new PlayerResult("Анна", 5, false));
        service.recordWin(new PlayerResult("Борис", 3, false));
        service.recordWin(new PlayerResult("Вера", 6, false));
        service.recordWin(new PlayerResult("Вера", 6, false));
        service.recordWin(new PlayerResult("Глеб", 3, false));

        List<String> order = service.getLeaderboard(null).getTop().stream()
                .map(PlayerStats::getNickname)
                .collect(Collectors.toList());

        assertEquals(List.of("Вера", "Борис", "Глеб", "Анна"), order);
    }

    @Test
    void topTenIsLimitedAndPlayerOutsideTopTenStillGetsRankAndAchievement() throws Exception {
        WordleStatisticsService service = newService(tempDir.resolve("top.json"));
        for (int i = 1; i <= 10; i++) {
            String nickname = String.format("Игрок%02d", i);
            service.recordWin(new PlayerResult(nickname, 1, false));
            service.recordWin(new PlayerResult(nickname, 1, false));
        }
        service.recordWin(new PlayerResult("Яков", 6, true));

        StatisticsResponse response = service.getLeaderboard("Яков");

        assertEquals(10, response.getTop().size());
        assertEquals("Игрок01", response.getTop().get(0).getNickname());
        assertFalse(response.getTop().stream().anyMatch(p -> p.getNickname().equals("Яков")));
        assertNotNull(response.getPlayer());
        assertEquals("Яков", response.getPlayer().getNickname());
        assertEquals(11, response.getPlayer().getRank());
        assertFalse(response.getPlayer().isInTop());
        assertEquals(1, response.getPlayer().getWins());
        assertEquals(6, response.getPlayer().getBestAttempts());
        assertEquals(1, response.getPlayer().getHintsUsed());

        StatisticsResponse leaderResponse = service.getLeaderboard("Игрок01");
        assertNotNull(leaderResponse.getPlayer());
        assertEquals(1, leaderResponse.getPlayer().getRank());
        assertTrue(leaderResponse.getPlayer().isInTop());
    }

    @Test
    void unknownAndBlankNicknamesReturnNoPlayer() throws Exception {
        WordleStatisticsService service = newService(tempDir.resolve("unknown.json"));
        service.recordWin(new PlayerResult("Алиса", 3, false));

        StatisticsResponse unknown = service.getLeaderboard("Неизвестный");
        assertEquals(1, unknown.getTop().size());
        assertEquals(null, unknown.getPlayer());
        assertEquals(null, service.getLeaderboard(null).getPlayer());
        assertEquals(null, service.getLeaderboard("   ").getPlayer());
    }

    @Test
    void storageFailureRollsBackInMemoryStats() throws Exception {
        Path file = tempDir.resolve("rollback.json");
        WordleStatisticsService service = newService(file);
        service.recordWin(new PlayerResult("Алиса", 4, false));

        Files.delete(file);
        Files.createDirectory(file);
        Files.writeString(file.resolve("blocker.txt"), "x", StandardCharsets.UTF_8);

        assertThrows(StatisticStorageException.class,
                () -> service.recordWin(new PlayerResult("Алиса", 2, true)));

        StatisticsResponse response = service.getLeaderboard("Алиса");
        assertNotNull(response.getPlayer());
        assertEquals(1, response.getPlayer().getWins());
        assertEquals(4, response.getPlayer().getBestAttempts());
        assertEquals(0, response.getPlayer().getHintsUsed());
        assertFalse(Files.exists(file.resolveSibling("rollback.json.tmp")));
    }

    @Test
    void invalidPlayerResultsAreRejectedBeforeChangingState() throws Exception {
        WordleStatisticsService service = newService(tempDir.resolve("validation.json"));
        assertThrows(IllegalArgumentException.class, () -> service.recordWin(null));
        assertThrows(IllegalArgumentException.class, () -> service.recordWin(new PlayerResult("   ", 3, false)));
        assertThrows(IllegalArgumentException.class, () -> service.recordWin(new PlayerResult("X".repeat(51), 3, false)));
        assertThrows(IllegalArgumentException.class, () -> service.recordWin(new PlayerResult("Алиса\nподделка", 3, false)));
        assertThrows(IllegalArgumentException.class, () -> service.recordWin(new PlayerResult("Алиса\u001B[31m", 3, false)));
        assertThrows(IllegalArgumentException.class, () -> service.recordWin(new PlayerResult("Алиса", 0, false)));
        assertThrows(IllegalArgumentException.class, () -> service.recordWin(new PlayerResult("Алиса", 7, false)));
        assertFalse(new PlayerStats("Алиса\nподделка", 1, 3, 0).isValid());
        assertTrue(service.getLeaderboard(null).getTop().isEmpty());
    }
}
