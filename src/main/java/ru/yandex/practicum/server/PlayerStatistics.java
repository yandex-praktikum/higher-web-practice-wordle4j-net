package ru.yandex.practicum.server;

import lombok.Data;

@Data
public class PlayerStatistics {
    private final Integer steps;
    private final Integer hintsCount;
}
