package ru.yandex.practicum;

import java.util.List;

public class LeaderboardResponse {
    private final List<LeaderboardEntry> top;
    private final LeaderboardEntry player;

    public LeaderboardResponse(List<LeaderboardEntry> top, LeaderboardEntry player) {
        this.top = top;
        this.player = player;
    }

    public List<LeaderboardEntry> getTop() {
        return top;
    }

    public LeaderboardEntry getPlayer() {
        return player;
    }
}
