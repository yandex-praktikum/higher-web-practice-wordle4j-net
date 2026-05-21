package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.io.PrintWriter;

import static org.junit.jupiter.api.Assertions.*;

class WordleHttpClientTest {

    @Test
    void winSubmissionJsonHasRequiredFields() {
        String json = JsonUtil.toWinSubmissionJson("ivan", 4, true);
        assertEquals("ivan", JsonUtil.extractStringField(json, "nickname"));
        assertEquals(4, JsonUtil.extractIntField(json, "steps"));
        assertTrue(JsonUtil.extractBooleanField(json, "usedHints"));
    }

    @Test
    void parseTopResponseReadsRank() {
        String json = JsonUtil.toTopResponseJson(
                java.util.List.of(new PlayerRecord("alice", 3, 2, false)),
                null,
                -1
        );
        PrintWriter log = new PrintWriter(System.out, true);
        Wordle.printTop(json);
        var entries = JsonUtil.parseTopResponse(json);
        assertEquals(1, entries.size());
        assertEquals("alice", entries.getFirst().getNickname());
        assertEquals(1, entries.getFirst().getRank());
    }
}
