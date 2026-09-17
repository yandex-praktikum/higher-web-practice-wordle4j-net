package ru.yandex.practicum;

public class PlayerRank {
    private final String nickname;
    private final int wins;

    public PlayerRank(String nickname, int wins) {
        this.nickname = nickname;
        this.wins = wins;
    }

    public String getNickname() {
        return nickname;
    }

    public int getWins() {
        return wins;
    }
}