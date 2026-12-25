package ru.yandex.practicum;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Накопленная статистика игрока по победам.
 */
public class PlayerStats {

    private String nickname;
    private int wins;
    private int bestAttempts;
    private int hintsUsed;

    public PlayerStats() {
    }

    public PlayerStats(String nickname, int wins, int bestAttempts, int hintsUsed) {
        this.nickname = nickname == null ? null : nickname.trim();
        this.wins = wins;
        this.bestAttempts = bestAttempts;
        this.hintsUsed = hintsUsed;
    }

    public void recordWin(int attempts, boolean usedHint) {
        if (attempts < 1 || attempts > WordleGame.MAX_ATTEMPTS) {
            throw new IllegalArgumentException("Некорректное количество попыток: " + attempts);
        }
        wins++;
        if (bestAttempts == 0 || attempts < bestAttempts) {
            bestAttempts = attempts;
        }
        if (usedHint) {
            hintsUsed++;
        }
    }

    public boolean isValid() {
        if (nickname == null) {
            return false;
        }
        String trimmed = nickname.trim();
        return !trimmed.isEmpty()
                && trimmed.length() <= 50
                && nickname.chars().noneMatch(Character::isISOControl)
                && wins >= 1
                && bestAttempts >= 1
                && bestAttempts <= WordleGame.MAX_ATTEMPTS
                && hintsUsed >= 0
                && hintsUsed <= wins;
    }

    public PlayerStats copy() {
        return new PlayerStats(nickname, wins, bestAttempts, hintsUsed);
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getBestAttempts() {
        return bestAttempts;
    }

    public void setBestAttempts(int bestAttempts) {
        this.bestAttempts = bestAttempts;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public void setHintsUsed(int hintsUsed) {
        this.hintsUsed = hintsUsed;
    }
}
