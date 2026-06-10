package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordleServerStatisticLoader {
    private static final Type STATISTIC_LIST_TYPE = new TypeToken<List<PlayerStatistic>>() {
    }.getType();

    private final File file;
    private final Gson gson = new Gson();
    private final PrintWriter log;

    public WordleServerStatisticLoader(String fileName, PrintWriter log) {
        this.file = new File(fileName);
        this.log = log;
    }

    public synchronized void saveWin(PlayerStatistic statistic) throws IOException {
        List<PlayerStatistic> statistics = loadAll();
        statistics.add(statistic);
        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            gson.toJson(statistics, writer);
        }
        log.println("Saved statistic for " + statistic.getNickname());
        log.flush();
    }

    public synchronized LeaderboardResponse getLeaderboard(String nickname) throws IOException {
        List<LeaderboardEntry> allEntries = buildEntries(loadAll());
        List<LeaderboardEntry> top = new ArrayList<LeaderboardEntry>(
                allEntries.subList(0, Math.min(10, allEntries.size())));
        LeaderboardEntry player = findEntry(allEntries, nickname);
        return new LeaderboardResponse(top, player);
    }

    public synchronized List<PlayerStatistic> loadAll() throws IOException {
        if (!file.exists()) {
            return new ArrayList<PlayerStatistic>();
        }
        if (Files.size(file.toPath()) == 0) {
            return new ArrayList<PlayerStatistic>();
        }
        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            List<PlayerStatistic> statistics = gson.fromJson(reader, STATISTIC_LIST_TYPE);
            if (statistics == null) {
                return new ArrayList<PlayerStatistic>();
            }
            return new ArrayList<PlayerStatistic>(statistics);
        }
    }

    private List<LeaderboardEntry> buildEntries(List<PlayerStatistic> statistics) {
        Map<String, List<PlayerStatistic>> byPlayer = new HashMap<String, List<PlayerStatistic>>();
        for (PlayerStatistic statistic : statistics) {
            if (statistic.getNickname() == null || statistic.getNickname().trim().isEmpty()) {
                continue;
            }
            String nickname = statistic.getNickname().trim();
            if (!byPlayer.containsKey(nickname)) {
                byPlayer.put(nickname, new ArrayList<PlayerStatistic>());
            }
            byPlayer.get(nickname).add(statistic);
        }

        List<LeaderboardEntry> entries = new ArrayList<LeaderboardEntry>();
        for (Map.Entry<String, List<PlayerStatistic>> entry : byPlayer.entrySet()) {
            int bestSteps = Integer.MAX_VALUE;
            int gamesWithHints = 0;
            for (PlayerStatistic statistic : entry.getValue()) {
                bestSteps = Math.min(bestSteps, statistic.getSteps());
                if (statistic.isHintsUsed()) {
                    gamesWithHints++;
                }
            }
            entries.add(new LeaderboardEntry(entry.getKey(), entry.getValue().size(), bestSteps, gamesWithHints));
        }

        Collections.sort(entries, new Comparator<LeaderboardEntry>() {
            @Override
            public int compare(LeaderboardEntry left, LeaderboardEntry right) {
                int winsCompare = Integer.compare(right.getWins(), left.getWins());
                if (winsCompare != 0) {
                    return winsCompare;
                }
                int stepsCompare = Integer.compare(left.getBestSteps(), right.getBestSteps());
                if (stepsCompare != 0) {
                    return stepsCompare;
                }
                return left.getNickname().compareToIgnoreCase(right.getNickname());
            }
        });
        return entries;
    }

    private LeaderboardEntry findEntry(List<LeaderboardEntry> entries, String nickname) {
        if (nickname == null) {
            return null;
        }
        for (LeaderboardEntry entry : entries) {
            if (entry.getNickname().equalsIgnoreCase(nickname.trim())) {
                return entry;
            }
        }
        return null;
    }
}
