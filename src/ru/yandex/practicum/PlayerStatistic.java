package ru.yandex.practicum;

public class PlayerStatistic {
    private String nickname;
    private int steps;
    private boolean hintsUsed;
    private long timestamp;

    public PlayerStatistic() {
    }

    public PlayerStatistic(String nickname, int steps, boolean hintsUsed) {
        this.nickname = nickname;
        this.steps = steps;
        this.hintsUsed = hintsUsed;
        this.timestamp = System.currentTimeMillis();
    }

    public String getNickname() {
        return nickname;
    }

    public int getSteps() {
        return steps;
    }

    public boolean isHintsUsed() {
        return hintsUsed;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
