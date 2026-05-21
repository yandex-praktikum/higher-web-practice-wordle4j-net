package ru.yandex.practicum;

public final class WordleConstants {

    public static final int WORD_LENGTH = 5;
    public static final int MAX_STEPS = 6;
    public static final int TOP_PLAYERS_LIMIT = 10;

    public static final String DICTIONARY_FILE = "words_ru.txt";
    public static final String LOG_FILE = "wordle.log";
    public static final String SERVER_LOG_FILE = "wordle-server.log";
    public static final String STATISTICS_FILE = "statistics.json";

    public static final String SERVER_HOST = "localhost";
    public static final int SERVER_PORT = 8080;
    public static final String STATS_POST_PATH = "/api/stats";
    public static final String TOP_GET_PATH = "/api/top";

    public static final char HINT_EXACT = '+';
    public static final char HINT_PRESENT = '^';
    public static final char HINT_ABSENT = '-';

    private WordleConstants() {
    }
}
