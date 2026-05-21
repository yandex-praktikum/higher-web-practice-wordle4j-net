package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilTest {

    @Test
    void roundTripStorageJson() {
        List<PlayerRecord> players = List.of(
                new PlayerRecord("ivan", 2, 3, true),
                new PlayerRecord("olga", 1, 4, false)
        );
        String json = JsonUtil.toStorageJson(players);
        List<PlayerRecord> parsed = JsonUtil.parsePlayersArray(json);
        assertEquals(2, parsed.size());
        assertEquals("ivan", parsed.getFirst().getNickname());
        assertEquals(2, parsed.getFirst().getWins());
    }

    @Test
    void extractFieldsFromSubmissionJson() {
        String json = JsonUtil.toWinSubmissionJson("tester", 5, true);
        assertEquals("tester", JsonUtil.extractStringField(json, "nickname"));
        assertEquals(5, JsonUtil.extractIntField(json, "steps"));
        assertTrue(JsonUtil.extractBooleanField(json, "usedHints"));
    }

    @Test
    void parseTopResponseRoundTrip() {
        String json = JsonUtil.toTopResponseJson(
                List.of(new PlayerRecord("bob", 5, 3, true)),
                new PlayerRecord("zoe", 1, 6, false),
                11
        );
        List<TopPlayerEntry> entries = JsonUtil.parseTopResponse(json);
        assertEquals(2, entries.size());
        assertTrue(entries.stream().anyMatch(e -> "bob".equals(e.getNickname())));
        assertTrue(entries.stream().anyMatch(e -> "zoe".equals(e.getNickname()) && e.getRank() == 11));
    }
}
