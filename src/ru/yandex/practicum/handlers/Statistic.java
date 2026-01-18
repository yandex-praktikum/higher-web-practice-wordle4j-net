package ru.yandex.practicum.handlers;

public class Statistic implements Comparable<Statistic>{
    private String nickname;
    private int steps;
    private boolean isHelp;
    private int attempts = 1;

    public Statistic() {
    }

    public Statistic(String nickname, int steps, boolean isHelp, int attempts) {
        this.nickname = nickname;
        this.steps = steps;
        this.isHelp = isHelp;
        this.attempts = attempts;
    }

    public Statistic(String nickname, int steps, boolean isHelp) {
        this.nickname = nickname;
        this.steps = steps;
        this.isHelp = isHelp;
    }

    public void mergeStatistic(Statistic statistic) {
        isHelp = statistic.isHelp || isHelp;
        steps = Math.min(steps, statistic.steps);
        attempts++;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getSteps() {
        return steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public boolean isHelp() {
        return isHelp;
    }

    public void setHelp(boolean help) {
        isHelp = help;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Statistic statistic = (Statistic) o;

        return nickname.equals(statistic.nickname);
    }

    @Override
    public int hashCode() {
        return nickname.hashCode();
    }

    @Override
    public int compareTo(Statistic o) {
        return -Integer.compare(this.attempts, o.attempts);
    }

    @Override
    public String toString() {
        return "имя пользователя='" + nickname + '\'' +
                ", количество шагов=" + steps +
                ", использовалась помощь=" + isHelp +
                ", количество попыток=" + attempts;
    }
}
