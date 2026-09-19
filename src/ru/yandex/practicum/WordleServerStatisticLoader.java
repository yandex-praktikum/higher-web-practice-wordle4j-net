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
        List<PlayerRank> ranked = rankAll();
        return new ArrayList<>(ranked.subList(0, Math.min(limit, ranked.size())));
    }

    // Топ-N плюс запись самого игрока, если он в топ-N не попал
    // тогда он добавляется дополнительной строкой со своим реальным рангом
    public synchronized List<PlayerRank> getTopWithPlayer(int limit, String nickname) {
        List<PlayerRank> ranked = rankAll();
        List<PlayerRank> top = new ArrayList<>(ranked.subList(0, Math.min(limit, ranked.size())));

        if (nickname != null && !nickname.isBlank()) {
            boolean alreadyInTop = top.stream().anyMatch(p -> p.getNickname().equals(nickname));
            if (!alreadyInTop) {
                ranked.stream()
                        .filter(p -> p.getNickname().equals(nickname))
                        .findFirst()
                        .ifPresent(top::add);
            }
        }
        return top;
    }

    private List<PlayerRank> rankAll() {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(winsByNickname.entrySet());
        entries.sort((a, b) -> b.getValue() - a.getValue());

        List<PlayerRank> ranked = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, Integer> entry = entries.get(i);
            ranked.add(new PlayerRank(entry.getKey(), entry.getValue(), i + 1));
        }
        return ranked;
    }
}