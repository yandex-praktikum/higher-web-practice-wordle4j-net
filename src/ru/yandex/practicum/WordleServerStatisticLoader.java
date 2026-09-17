package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class WordleServerStatisticLoader {

    private final String fileName;
    private final PrintWriter log;
    private final Gson gson = new Gson();
    private final Map<String, Integer> winsByNickname;

    public WordleServerStatisticLoader(String fileName, PrintWriter log) throws StatisticLoadException {
        this.fileName = fileName;
        this.log = log;
        this.winsByNickname = load();
    }

    private Map<String, Integer> load() throws StatisticLoadException {
        File file = new File(fileName);
        if (!file.exists()) {
            log.println("Файл статистики не найден, создаётся новый: " + fileName);
            return new LinkedHashMap<>();
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<LinkedHashMap<String, Integer>>() {}.getType();
            Map<String, Integer> loaded = gson.fromJson(reader, type);
            return loaded != null ? loaded : new LinkedHashMap<>();
        } catch (IOException e) {
            log.println("Не удалось прочитать файл статистики: " + e);
            throw new StatisticLoadException("Не удалось загрузить статистику из файла: " + fileName, e);
        }
    }

    public synchronized void recordResult(GameResult result) throws StatisticLoadException {
        winsByNickname.merge(result.getNickname(), 1, Integer::sum);
        save();
    }

    private void save() throws StatisticLoadException {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8)) {
            gson.toJson(winsByNickname, writer);
        } catch (IOException e) {
            log.println("Не удалось сохранить статистику: " + e);
            throw new StatisticLoadException("Не удалось сохранить статистику в файл: " + fileName, e);
        }
    }

    public synchronized List<PlayerRank> getTop(int limit) {
        List<PlayerRank> ranks = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : winsByNickname.entrySet()) {
            ranks.add(new PlayerRank(entry.getKey(), entry.getValue()));
        }
        ranks.sort((a, b) -> b.getWins() - a.getWins());
        return ranks.subList(0, Math.min(limit, ranks.size()));
    }
}