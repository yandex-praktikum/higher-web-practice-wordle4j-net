package ru.yandex.practicum;

import java.util.List;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Ответ GET /stats: топ-10 и достижение запрошенного игрока.
 */
public class StatisticsResponse {

    private List<PlayerStats> top;
    private PlayerView player;

    public StatisticsResponse() {
    }

    public StatisticsResponse(List<PlayerStats> top, PlayerView player) {
        this.top = top;
        this.player = player;
    }

    public List<PlayerStats> getTop() {
        return top;
    }

    public void setTop(List<PlayerStats> top) {
        this.top = top;
    }

    public PlayerView getPlayer() {
        return player;
    }

    public void setPlayer(PlayerView player) {
        this.player = player;
    }

    /**
     * Представление игрока в рейтинге с его абсолютным местом.
     */
    public static class PlayerView {

        private String nickname;
        private int wins;
        private int bestAttempts;
        private int hintsUsed;
        private int rank;
        private boolean inTop;

        public PlayerView() {
        }

        public PlayerView(PlayerStats stats, int rank, boolean inTop) {
            this.nickname = stats.getNickname();
            this.wins = stats.getWins();
            this.bestAttempts = stats.getBestAttempts();
            this.hintsUsed = stats.getHintsUsed();
            this.rank = rank;
            this.inTop = inTop;
        }

        public String getNickname() {
            return nickname;
        }

        public int getWins() {
            return wins;
        }

        public int getBestAttempts() {
            return bestAttempts;
        }

        public int getHintsUsed() {
            return hintsUsed;
        }

        public int getRank() {
            return rank;
        }

        public boolean isInTop() {
            return inTop;
        }
    }
}
