package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JsonUtil {

    private static final Pattern STRING_FIELD = Pattern.compile("\"(\\w+)\"\\s*:\\s*\"([^\"]*)\"");

    private JsonUtil() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static String toWinSubmissionJson(String nickname, int steps, boolean usedHints) {
        StringBuilder json = new StringBuilder();
        json.append('{');
        json.append("\"nickname\":\"").append(escape(nickname)).append("\",");
        json.append("\"steps\":").append(steps).append(',');
        json.append("\"usedHints\":").append(usedHints);
        json.append('}');
        return json.toString();
    }

    public static String toPlayerJson(PlayerRecord player, int rank) {
        StringBuilder json = new StringBuilder();
        json.append('{');
        json.append("\"nickname\":\"").append(escape(player.getNickname())).append("\",");
        json.append("\"wins\":").append(player.getWins()).append(',');
        json.append("\"lastSteps\":").append(player.getLastSteps()).append(',');
        json.append("\"usedHints\":").append(player.isLastUsedHints()).append(',');
        json.append("\"rank\":").append(rank);
        json.append('}');
        return json.toString();
    }

    public static String toTopResponseJson(List<PlayerRecord> top, PlayerRecord requester, int requesterRank) {
        StringBuilder json = new StringBuilder();
        json.append("{\"top\":[");
        for (int i = 0; i < top.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(toPlayerJson(top.get(i), i + 1));
        }
        json.append(']');
        if (requester != null) {
            json.append(",\"requester\":");
            json.append(toPlayerJson(requester, requesterRank));
        }
        json.append('}');
        return json.toString();
    }

    public static String extractStringField(String json, String fieldName) {
        Matcher matcher = STRING_FIELD.matcher(json);
        while (matcher.find()) {
            if (fieldName.equals(matcher.group(1))) {
                return matcher.group(2);
            }
        }
        return null;
    }

    public static int extractIntField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return -1;
    }

    public static boolean extractBooleanField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*(true|false)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Boolean.parseBoolean(matcher.group(1));
        }
        return false;
    }

    public static List<PlayerRecord> parsePlayersArray(String json) {
        List<PlayerRecord> players = new ArrayList<>();
        Pattern playerPattern = Pattern.compile(
                "\\{\\s*\"nickname\"\\s*:\\s*\"([^\"]*)\"\\s*,\\s*\"wins\"\\s*:\\s*(\\d+)"
                        + "\\s*,\\s*\"lastSteps\"\\s*:\\s*(\\d+)\\s*,\\s*\"usedHints\"\\s*:\\s*(true|false)");
        Matcher matcher = playerPattern.matcher(json);
        while (matcher.find()) {
            players.add(new PlayerRecord(
                    matcher.group(1),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)),
                    Boolean.parseBoolean(matcher.group(4))
            ));
        }
        return players;
    }

    public static List<TopPlayerEntry> parseTopResponse(String json) {
        List<TopPlayerEntry> entries = new ArrayList<>();
        Pattern topPlayerPattern = Pattern.compile(
                "\\{\\s*\"nickname\"\\s*:\\s*\"([^\"]*)\"\\s*,\\s*\"wins\"\\s*:\\s*(\\d+)"
                        + "\\s*,\\s*\"lastSteps\"\\s*:\\s*(\\d+)\\s*,\\s*\"usedHints\"\\s*:\\s*(true|false)"
                        + "\\s*,\\s*\"rank\"\\s*:\\s*(\\d+)");
        Matcher matcher = topPlayerPattern.matcher(json);
        while (matcher.find()) {
            entries.add(new TopPlayerEntry(
                    matcher.group(1),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)),
                    Boolean.parseBoolean(matcher.group(4)),
                    Integer.parseInt(matcher.group(5))
            ));
        }
        return entries;
    }

    public static String toStorageJson(List<PlayerRecord> players) {
        StringBuilder json = new StringBuilder();
        json.append("{\"players\":[");
        for (int i = 0; i < players.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            PlayerRecord player = players.get(i);
            json.append('{');
            json.append("\"nickname\":\"").append(escape(player.getNickname())).append("\",");
            json.append("\"wins\":").append(player.getWins()).append(',');
            json.append("\"lastSteps\":").append(player.getLastSteps()).append(',');
            json.append("\"usedHints\":").append(player.isLastUsedHints());
            json.append('}');
        }
        json.append("]}");
        return json.toString();
    }
}
