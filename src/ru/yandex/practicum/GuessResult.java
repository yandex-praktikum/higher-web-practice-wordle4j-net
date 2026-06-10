package ru.yandex.practicum;

public class GuessResult {
    private final String word;
    private final String pattern;

    public GuessResult(String word, String pattern) {
        this.word = word;
        this.pattern = pattern;
    }

    public String getWord() {
        return word;
    }

    public String getPattern() {
        return pattern;
    }
}
