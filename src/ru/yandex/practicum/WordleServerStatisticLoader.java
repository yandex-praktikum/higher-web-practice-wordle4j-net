package ru.yandex.practicum;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Загрузка и сохранение статистики побед в JSON-файл.
 */
public class WordleServerStatisticLoader {

    private final String fileName;
    private final PrintWriter log;
    private final Map<String, PlayerRecord> playersByNickname;

    public WordleServerStatisticLoader(String fileName, PrintWriter log) {
        this.fileName = fileName;
        this.log = log;
        this.playersByNickname = new HashMap<>();
        loadFromFile();
    }

    private void loadFromFile() {
        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            return;
        }

        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            List<PlayerRecord> loaded = JsonUtil.parsePlayersArray(json);
            for (PlayerRecord player : loaded) {
                playersByNickname.put(player.getNickname().toLowerCase(), player);
            }
            log.println("Загружена статистика игроков: " + playersByNickname.size());
        } catch (IOException e) {
            log.println("Ошибка чтения статистики: " + e.getMessage());
        }
    }

    public synchronized void saveWin(String nickname, int steps, boolean usedHints) throws IOException {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("Никнейм не может быть пустым");
        }

        String key = nickname.trim().toLowerCase();
        PlayerRecord player = playersByNickname.get(key);
        if (player == null) {
            player = new PlayerRecord(nickname.trim());
            playersByNickname.put(key, player);
        }
        player.addWin(steps, usedHints);
        persist();
    }

    public synchronized List<PlayerRecord> getTopPlayers(int limit) {
        List<PlayerRecord> sorted = new ArrayList<>(playersByNickname.values());
        sorted.sort(Comparator.comparingInt(PlayerRecord::getWins).reversed()
                .thenComparing(PlayerRecord::getNickname));
        if (sorted.size() <= limit) {
            return sorted;
        }
        return sorted.subList(0, limit);
    }

    public synchronized PlayerRecord findPlayer(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return null;
        }
        return playersByNickname.get(nickname.trim().toLowerCase());
    }

    public synchronized int getRank(String nickname) {
        List<PlayerRecord> sorted = new ArrayList<>(playersByNickname.values());
        sorted.sort(Comparator.comparingInt(PlayerRecord::getWins).reversed()
                .thenComparing(PlayerRecord::getNickname));
        String key = nickname.trim().toLowerCase();
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i).getNickname().toLowerCase().equals(key)) {
                return i + 1;
            }
        }
        return -1;
    }

    private void persist() throws IOException {
        Path path = Path.of(fileName);
        String json = JsonUtil.toStorageJson(new ArrayList<>(playersByNickname.values()));
        Files.writeString(path, json, StandardCharsets.UTF_8);
    }
}
