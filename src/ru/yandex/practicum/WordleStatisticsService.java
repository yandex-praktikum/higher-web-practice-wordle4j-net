package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Потокобезопасный учёт побед, рейтинг и позиция игрока вне топ-10.
 */
public class WordleStatisticsService {

    private static final int TOP_LIMIT = 10;
    private final WordleServerStatisticLoader loader;
    private final PrintWriter log;
    private final Map<String, PlayerStats> players = new LinkedHashMap<>();

    public WordleStatisticsService(WordleServerStatisticLoader loader, PrintWriter log) throws StatisticStorageException {
        this.loader = Objects.requireNonNull(loader, "loader");
        this.log = Objects.requireNonNull(log, "log");
        for (PlayerStats stats : loader.loadStatistics()) {
            PlayerStats copy = stats.copy();
            if (players.put(copy.getNickname(), copy) != null) {
                throw new StatisticStorageException("В файле статистики найден дублирующийся игрок: " + copy.getNickname());
            }
        }
    }

    public synchronized PlayerStats recordWin(PlayerResult result) throws StatisticStorageException {
        if (result == null) {
            throw new IllegalArgumentException("Результат игрока не передан");
        }
        result.validate();
        String nickname = result.normalizedNickname();
        PlayerStats previous = players.get(nickname);
        PlayerStats updated = previous == null ? new PlayerStats(nickname, 0, 0, 0) : previous.copy();
        updated.recordWin(result.getAttempts(), result.isUsedHint());
        players.put(nickname, updated);
        try {
            loader.saveStatistics(players.values());
        } catch (StatisticStorageException e) {
            if (previous == null) {
                players.remove(nickname);
            } else {
                players.put(nickname, previous);
            }
            throw e;
        }
        log.println("Записана победа: " + nickname + ", попыток: " + result.getAttempts()
                + ", подсказка: " + result.isUsedHint());
        return updated.copy();
    }

    public synchronized StatisticsResponse getLeaderboard(String nickname) {
        List<PlayerStats> sorted = new ArrayList<>(players.values());
        sorted.sort(Comparator
                .comparingInt(PlayerStats::getWins).reversed()
                .thenComparingInt(PlayerStats::getBestAttempts)
                .thenComparing(PlayerStats::getNickname, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(PlayerStats::getNickname));

        List<PlayerStats> top = new ArrayList<>();
        for (int i = 0; i < sorted.size() && i < TOP_LIMIT; i++) {
            top.add(sorted.get(i).copy());
        }

        StatisticsResponse.PlayerView playerView = null;
        String requestedNickname = nickname == null ? "" : nickname.trim();
        if (!requestedNickname.isEmpty()) {
            for (int i = 0; i < sorted.size(); i++) {
                if (sorted.get(i).getNickname().equals(requestedNickname)) {
                    int rank = i + 1;
                    playerView = new StatisticsResponse.PlayerView(sorted.get(i), rank, rank <= TOP_LIMIT);
                    break;
                }
            }
        }
        return new StatisticsResponse(Collections.unmodifiableList(top), playerView);
    }
}
