package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Загрузка и атомарное сохранение статистики игроков в JSON.
 */
public class WordleServerStatisticLoader {

    private static final Type PLAYER_LIST_TYPE = new TypeToken<List<PlayerStats>>() {
    }.getType();

    private final Path filePath;
    private final PrintWriter log;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public WordleServerStatisticLoader(Path filePath, PrintWriter log) {
        this.filePath = Objects.requireNonNull(filePath, "filePath");
        this.log = Objects.requireNonNull(log, "log");
    }

    public List<PlayerStats> loadStatistics() throws StatisticStorageException {
        if (!Files.exists(filePath)) {
            log.println("Файл статистики ещё не создан: " + filePath);
            return new ArrayList<>();
        }
        if (!Files.isRegularFile(filePath)) {
            throw new StatisticStorageException("Путь статистики не является файлом: " + filePath);
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            StringBuilder content = new StringBuilder();
            boolean firstLine = true;
            String line;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
                        line = line.substring(1);
                    }
                    firstLine = false;
                }
                if (content.length() > 0) {
                    content.append('\n');
                }
                content.append(line);
            }
            if (content.toString().trim().isEmpty()) {
                return new ArrayList<>();
            }
            List<PlayerStats> loaded = gson.fromJson(content.toString(), PLAYER_LIST_TYPE);
            if (loaded == null) {
                throw new StatisticStorageException("Файл статистики пуст: " + filePath);
            }
            List<PlayerStats> result = new ArrayList<>();
            for (PlayerStats stats : loaded) {
                if (stats == null || !stats.isValid()) {
                    throw new StatisticStorageException("Файл статистики содержит некорректные данные: " + filePath);
                }
                result.add(stats.copy());
            }
            log.println("Статистика загружена: " + filePath + ", игроков: " + result.size());
            return result;
        } catch (JsonParseException e) {
            throw new StatisticStorageException("Файл статистики повреждён: " + filePath, e);
        } catch (IOException e) {
            throw new StatisticStorageException("Не удалось прочитать файл статистики " + filePath + ": " + e.getMessage(), e);
        }
    }

    public void saveStatistics(Collection<PlayerStats> players) throws StatisticStorageException {
        if (players == null) {
            throw new StatisticStorageException("Не передана коллекция статистики для сохранения");
        }
        List<PlayerStats> snapshot = new ArrayList<>();
        for (PlayerStats stats : players) {
            if (stats == null || !stats.isValid()) {
                throw new StatisticStorageException("Попытка сохранить некорректную статистику игрока");
            }
            snapshot.add(stats.copy());
        }
        Path target = filePath.toAbsolutePath().normalize();
        Path parent = target.getParent();
        Path temp = target.resolveSibling(target.getFileName().toString() + ".tmp");
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String json = gson.toJson(snapshot, PLAYER_LIST_TYPE);
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temp,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            )) {
                writer.write(json);
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            log.println("Статистика сохранена: " + filePath + ", игроков: " + snapshot.size());
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // Временный файл не критичен для сообщения об основной ошибке.
            }
            throw new StatisticStorageException("Не удалось сохранить статистику в " + filePath + ": " + e.getMessage(), e);
        }
    }

    public Path getFilePath() {
        return filePath;
    }
}
