package ru.yandex.practicum;

public class LeaderboardEntry {
    private final String nickname;
    private final int wins;
    private final int bestSteps;
    private final int gamesWithHints;

    public LeaderboardEntry(String nickname, int wins, int bestSteps, int gamesWithHints) {
        this.nickname = nickname;
        this.wins = wins;
        this.bestSteps = bestSteps;
        this.gamesWithHints = gamesWithHints;
    }

    public String getNickname() {
        return nickname;
    }

    public int getWins() {
        return wins;
    }

    public int getBestSteps() {
        return bestSteps;
    }

    public int getGamesWithHints() {
        return gamesWithHints;
    }
}
