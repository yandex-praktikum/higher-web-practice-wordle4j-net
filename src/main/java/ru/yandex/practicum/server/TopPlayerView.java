package ru.yandex.practicum.server;

import lombok.Value;

@Value
public class TopPlayerView {
    Integer position;
    String nickname;
    Integer winsCount;

    @Override
    public String toString() {
        return  position + ". " + nickname + " Wins: " + winsCount;
    }
}
