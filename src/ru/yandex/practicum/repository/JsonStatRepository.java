package ru.yandex.practicum.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import ru.yandex.practicum.model.GameResult;
import ru.yandex.practicum.model.PlayerStats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class JsonStatRepository {
    private static final String FILE_PATH = "stats.json";
    private final ObjectMapper mapper;
    private final Map<String, PlayerStats> stats;

    public JsonStatRepository() {
        this.mapper = new ObjectMapper();
        this.stats = new HashMap<>();
        load();
    }

    public void addResult(GameResult result) {
        PlayerStats current = stats.getOrDefault(result.nickname(),
                new PlayerStats(result.nickname(), 0, 0, false));
        stats.put(result.nickname(), new PlayerStats(
                result.nickname(),
                current.wins() + 1,
                current.totalAttempts() + result.attemptsUsed(),
                current.usedHints() || result.usedHints()
        ));
        save();
    }

    public List<PlayerStats> getTop10() {
        return stats.values().stream()
                .sorted(PlayerStats.BY_WINS_DESC)
                .limit(10)
                .toList();
    }

    private void load() {
        Path path = Paths.get(FILE_PATH);
        if (!Files.exists(path)) {
            return;
        }
        try {
            CollectionType listType = mapper.getTypeFactory().constructCollectionType(List.class, GameResult.class);
            List<GameResult> results = mapper.readValue(Files.readString(path), listType);
            for (GameResult r : results) {
                addResult(r);
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки статистики: " + e.getMessage());
        }
    }

    private void save() {
        try {
            List<GameResult> results = new ArrayList<>();
            for (PlayerStats s : stats.values()) {
                for (int i = 0; i < s.wins(); i++) {
                    results.add(new GameResult(s.nickname(), (int) s.averageAttempts(), s.usedHints()));
                }
            }
            Files.writeString(Paths.get(FILE_PATH), mapper.writerWithDefaultPrettyPrinter().writeValueAsString(results));
        } catch (IOException e) {
            System.err.println("Ошибка сохранения статистики: " + e.getMessage());
        }
    }
}