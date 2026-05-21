package ru.yandex.practicum;

public class PlayerRecord {

    private final String nickname;
    private int wins;
    private int lastSteps;
    private boolean lastUsedHints;

    public PlayerRecord(String nickname) {
        this.nickname = nickname;
        this.wins = 0;
        this.lastSteps = 0;
        this.lastUsedHints = false;
    }

    public PlayerRecord(String nickname, int wins, int lastSteps, boolean lastUsedHints) {
        this.nickname = nickname;
        this.wins = wins;
        this.lastSteps = lastSteps;
        this.lastUsedHints = lastUsedHints;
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

    public boolean isLastUsedHints() {
        return lastUsedHints;
    }

    public void addWin(int steps, boolean usedHints) {
        wins++;
        lastSteps = steps;
        lastUsedHints = usedHints;
    }
}
