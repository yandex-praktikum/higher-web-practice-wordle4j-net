package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.WordleNotGameException;
import ru.yandex.practicum.models.PlayerHistory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * этот класс должен выполнять рутинные процедуры по хранению результатов игроков
 */
public class WordleServerStatisticLoader {
    private final String filePath = "stats.json";

    public List<PlayerHistory> loadAllStats() {
        List<PlayerHistory> statsList = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return statsList;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.contains("{") && line.contains("}")) {

                    int nickIdx = line.indexOf("\"nickname\":\"") + 12;
                    int nickEnd = line.indexOf("\"", nickIdx);
                    String nickname = line.substring(nickIdx, nickEnd);

                    PlayerHistory existingPlayer = null;
                    for (PlayerHistory p : statsList) {
                        if (p.getName().equalsIgnoreCase(nickname)) {
                            existingPlayer = p;
                            break;
                        }
                    }

                    if (existingPlayer != null) {
                        existingPlayer.addWin(0, false);
                    } else {
                        PlayerHistory newPlayer = new PlayerHistory(nickname, 0, false);
                        statsList.add(newPlayer);
                    }
                }
            }
        } catch (IOException e) {
            throw new WordleNotGameException("Ошибка чтения файла статистики");
        }
        return statsList;
    }

    public void saveResult(String nickname, int steps, boolean usedHelp) {

        try (PrintWriter printWriter = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(filePath, true), StandardCharsets.UTF_8))) {

            printWriter.println(String.format("  {\"nickname\":\"%s\", \"winsCount\":1}", nickname.trim()));

        } catch (IOException e) {
            throw new WordleNotGameException("Ошибка при сохранении файла статистики");
        }
    }
}
