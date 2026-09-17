package ru.yandex.practicum;

public class GameResult {
    private final String nickname;
    private final int steps;
    private final boolean usedHint;

    public GameResult(String nickname, int steps, boolean usedHint) {
        this.nickname = nickname;
        this.steps = steps;
        this.usedHint = usedHint;
    }

    public String getNickname() {
        return nickname;
    }

    public int getSteps() {
        return steps;
    }

    public boolean isUsedHint() {
        return usedHint;
    }
}