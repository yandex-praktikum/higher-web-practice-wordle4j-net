package ru.yandex.practicum.models;

public class PlayerHistory {
    private final String name;
    private int winsCount;
    private int totalSteps;
    private boolean usedHints;

    public PlayerHistory(String name, int steps, boolean usedHints) {
        this.name = name;
        this.winsCount = 1;
        this.totalSteps = steps;
        this.usedHints = usedHints;
    }

    public String getName() { return name; }
    public int getWinsCount() { return winsCount; }
    public int getTotalSteps() { return totalSteps; }
    public boolean isUsedHints() { return usedHints; }

    public void addWin(int steps, boolean usedHints) {
        this.winsCount++;
        this.totalSteps += steps;

        if (usedHints) {
            this.usedHints = true;
        }
    }
}
