package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ru.yandex.practicum.exception.StatisticLoaderException;
import ru.yandex.practicum.handlers.Statistic;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * этот класс должен выполнять рутинные процедуры по хранению результатов игроков
 */
public class WordleServerStatisticLoader {

    private final Path file;
    private List<Statistic> uniqueSortedNumbers;
    private Gson gson;

    public WordleServerStatisticLoader(Path file, Gson gson) {
        this.file = file;
        this.gson = gson;
        readFromFile();
    }

    private void readFromFile() {
        try {
            if (Files.exists(file)) {
                byte[] encodedBytes = Files.readAllBytes(file);
                String content = new String(encodedBytes, StandardCharsets.UTF_8);
                Type setType = new TypeToken<ArrayList<Statistic>>() {}.getType();
                uniqueSortedNumbers = gson.fromJson(content, setType);
            }
            if (uniqueSortedNumbers == null) {
                uniqueSortedNumbers = new ArrayList<>();
            }
        } catch (IOException e) {
            throw new StatisticLoaderException("Не удалось прочитать файл " + file.getFileName(), e);
        }
    }

    private void save() {
        String statistic = gson.toJson(uniqueSortedNumbers);
        try (FileWriter fileWriter = new FileWriter(file.toFile()); BufferedWriter bufferedWriter = new BufferedWriter(fileWriter)) {
            bufferedWriter.write(statistic);
        } catch (IOException e) {
            throw new StatisticLoaderException("Не удалось сохранить статистику в файл " + file.getFileName(), e);
        }
    }

    public List<Statistic> getStatistics() {
        return uniqueSortedNumbers.stream().sorted(Statistic::compareTo).limit(10).collect(Collectors.toList());
    }

    public void addStatistic(Statistic statistic) {
        Optional<Statistic> oldStatistic = uniqueSortedNumbers.stream().
                filter(statistic1 -> statistic1.getNickname().equals(statistic.getNickname())).findFirst();
        if (oldStatistic.isPresent())
            oldStatistic.get().mergeStatistic(statistic);
        else
            uniqueSortedNumbers.add(statistic);
        save();
    }
}
