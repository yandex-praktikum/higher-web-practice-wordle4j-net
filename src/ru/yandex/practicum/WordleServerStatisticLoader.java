package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class WordleServerStatisticLoader {

    private final String fileName;

    public WordleServerStatisticLoader(String fileName) {
        this.fileName = fileName;
    }

    public Map<String, Integer> load() {
        Map<String, Integer> stats = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // формат: nickname:wins
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    stats.put(parts[0], Integer.parseInt(parts[1]));
                }
            }
        } catch (Exception ignored) {
            // если файла нет — стартуем с пустой статистикой
        }

        return stats;
    }

    public void save(Map<String, Integer> stats) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            for (Map.Entry<String, Integer> entry : stats.entrySet()) {
                writer.println(entry.getKey() + ":" + entry.getValue());
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка сохранения статистики", e);
        }
    }
}
