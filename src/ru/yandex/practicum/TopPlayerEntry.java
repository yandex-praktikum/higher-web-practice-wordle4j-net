package ru.yandex.practicum;

public class TopPlayerEntry {

    private final String nickname;
    private final int wins;
    private final int lastSteps;
    private final boolean usedHints;
    private final int rank;

    public TopPlayerEntry(String nickname, int wins, int lastSteps, boolean usedHints, int rank) {
        this.nickname = nickname;
        this.wins = wins;
        this.lastSteps = lastSteps;
        this.usedHints = usedHints;
        this.rank = rank;
    }

    public String getNickname() {
        return nickname;
    }

    public int getWins() {
        return wins;
    }

    public int getLastSteps() {
        return lastSteps;
    }

    public boolean isUsedHints() {
        return usedHints;
    }

    public int getRank() {
        return rank;
    }
}
