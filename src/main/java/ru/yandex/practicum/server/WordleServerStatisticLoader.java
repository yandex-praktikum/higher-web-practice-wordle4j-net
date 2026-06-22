package ru.yandex.practicum.server;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import ru.yandex.practicum.exceptions.StatisticsReadException;
import ru.yandex.practicum.exceptions.StatisticsSaveException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * этот класс должен выполнять рутинные процедуры по хранению результатов игроков
 */
@Slf4j
public class WordleServerStatisticLoader {
    private final String filename;
    @Getter
    private final Gson gson;
    @Getter
    private final Map<String, List<PlayerStatistics>> statistics;

    public WordleServerStatisticLoader(String filename) {
        this.filename = filename;
        this.gson = new Gson();
        this.statistics = loadFromFile();
    }

    private Map<String, List<PlayerStatistics>> loadFromFile() {
        File file = new File(filename);
        if (!file.exists()) {
            log.info("Файл статистики не найден, запись в пустой файл");
            return new HashMap<>();
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            log.info("Чтение файла статистики");
            StringBuilder builder = new StringBuilder();
            while (reader.ready()) {
                builder.append(reader.readLine());
            }
            return gson.fromJson(builder.toString(), new StatisticsMapTypeToken().getType());
        } catch (IOException | JsonSyntaxException e) {
            log.error("Ошибка при загрузке статистики игроков");
            throw new StatisticsReadException("Ошибка при загрузке статистики игроков");
        }
    }

    private void save() {
        File file = new File(filename);
        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            log.info("Запись файла статистики");
            gson.toJson(statistics, writer);
        } catch (IOException e) {
            log.error("Невозможно сохранить статистику");
            throw new StatisticsSaveException("Невозможно сохранить статистику");
        }
    }

    public void addPlayerStatistics(String nickname, PlayerStatistics stat) {
        log.info("Запись статистики игрока {}", nickname);
        statistics.computeIfAbsent(nickname, k -> new ArrayList<>()).add(stat);
        save();
    }

    static class StatisticsMapTypeToken extends TypeToken<Map<String, List<PlayerStatistics>>> {

    }
}

