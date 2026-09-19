package ru.yandex.practicum;

public class PlayerRank {
    private final String nickname;
    private final int wins;
    private final int rank;

    public PlayerRank(String nickname, int wins, int rank) {
        this.nickname = nickname;
        this.wins = wins;
        this.rank = rank;
    }

    public String getNickname() {
        return nickname;
    }

    public int getWins() {
        return wins;
    }

    public int getRank() {
        return rank;
    }
}