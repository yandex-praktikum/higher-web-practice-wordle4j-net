package ru.yandex.practicum.model;

import java.util.Comparator;

public record PlayerStats(String nickname, int wins, int totalAttempts, boolean usedHints) {
    public double averageAttempts() {
        return wins == 0 ? 0 : (double) totalAttempts / wins;
    }

    public static final Comparator<PlayerStats> BY_WINS_DESC = Comparator.comparingInt(PlayerStats::wins).reversed()
                    .thenComparingDouble(PlayerStats::averageAttempts);
}