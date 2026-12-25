package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Результат одной победы, который клиент отправляет на сервер.
 */
public class PlayerResult {

    private String nickname;
    private int attempts;
    private boolean usedHint;

    public PlayerResult() {
    }

    public PlayerResult(String nickname, int attempts, boolean usedHint) {
        this.nickname = nickname;
        this.attempts = attempts;
        this.usedHint = usedHint;
    }

    public void validate() {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Никнейм не может быть пустым");
        }
        if (nickname.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Никнейм не должен содержать управляющие символы");
        }
        if (nickname.trim().length() > 50) {
            throw new IllegalArgumentException("Никнейм не должен быть длиннее 50 символов");
        }
        if (attempts < 1 || attempts > WordleGame.MAX_ATTEMPTS) {
            throw new IllegalArgumentException("Количество попыток должно быть от 1 до " + WordleGame.MAX_ATTEMPTS);
        }
    }

    public String normalizedNickname() {
        return nickname == null ? "" : nickname.trim();
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public boolean isUsedHint() {
        return usedHint;
    }

    public void setUsedHint(boolean usedHint) {
        this.usedHint = usedHint;
    }
}
