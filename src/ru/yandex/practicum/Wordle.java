package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Точка входа консольной игры «Игра в слова» и клиентский сценарий статистики.
 */
public class Wordle {

    public static void main(String[] args) {
        String dictionaryPath = args.length > 0 ? args[0] : "words_ru.txt";
        String logPath = args.length > 1 ? args[1] : "wordle.log";
        String serverUrl = args.length > 2 ? args[2] : WordleServerClient.DEFAULT_BASE_URL;
        try (PrintWriter log = WordleLog.open(logPath)) {
            try {
                WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
                WordleDictionary dictionary = loader.load(dictionaryPath);
                WordleGame game = new WordleGame(dictionary, log);
                WordleServerClient client = new WordleServerClient(serverUrl, log);
                BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(System.out, true);
                play(game, in, out, log, client);
            } catch (WordleException e) {
                logError(log, e);
                System.err.println("Ошибка: " + e.getMessage());
            } catch (IOException | RuntimeException e) {
                logError(log, e);
                System.err.println("Непредвиденная ошибка: " + e.getMessage());
            }
        } catch (LogFileException e) {
            System.err.println("Не удалось открыть лог-файл: " + e.getMessage());
        }
    }

    static void play(WordleGame game, BufferedReader in, PrintWriter out, PrintWriter log, WordleServerClient client)
            throws IOException {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(in, "in");
        Objects.requireNonNull(out, "out");
        Objects.requireNonNull(log, "log");

        out.println("Добро пожаловать в «Игру в слова»! Загадано слово из пяти русских букв.");
        out.println("У вас " + WordleGame.MAX_ATTEMPTS + " попыток. Пустой ввод (Enter) — подсказка компьютера.");
        while (!game.isFinished()) {
            out.println("Осталось попыток: " + game.getStepsRemaining() + ".");
            out.print("Введите слово: ");
            out.flush();
            String input = in.readLine();
            if (input == null) {
                out.println();
                out.println("Игра прервана. Загаданное слово: " + game.getAnswer() + ".");
                log.println("Ввод завершён до окончания игры; загаданное слово: " + game.getAnswer());
                return;
            }
            if (input.trim().isEmpty()) {
                String feedback = game.submitHintGuess();
                out.println("Компьютер: " + game.getLastAttempt() + " -> " + feedback);
                continue;
            }
            try {
                String feedback = game.submitGuess(input);
                out.println(game.getLastAttempt() + " -> " + feedback);
            } catch (InvalidWordException | WordNotFoundInDictionary e) {
                out.println(e.getMessage());
                log.println("Ввод отклонён: " + e.getMessage());
            }
        }

        if (game.isWon()) {
            out.println("Вы победили! Загаданное слово: " + game.getAnswer()
                    + ". Попыток использовано: " + game.getAttempts().size() + ".");
            log.println("Победа; попыток: " + game.getAttempts().size()
                    + "; подсказка использована: " + game.hasUsedHint());
            if (client != null) {
                sendStatistics(game, in, out, log, client);
            }
        } else {
            out.println("Попытки закончились. Загаданное слово: " + game.getAnswer() + ".");
            log.println("Поражение; загаданное слово: " + game.getAnswer());
        }
    }

    private static void sendStatistics(WordleGame game, BufferedReader in, PrintWriter out, PrintWriter log,
                                       WordleServerClient client) throws IOException {
        String nickname = null;
        while (nickname == null) {
            out.print("Введите никнейм для отправки результата: ");
            out.flush();
            String line = in.readLine();
            if (line == null) {
                out.println();
                out.println("Статистика не отправлена: никнейм не указан.");
                log.println("Никнейм не указан, статистика не отправлена");
                return;
            }
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                out.println("Никнейм не может быть пустым.");
            } else if (trimmed.chars().anyMatch(Character::isISOControl)) {
                out.println("Никнейм не должен содержать управляющие символы.");
            } else if (trimmed.length() > 50) {
                out.println("Никнейм не должен быть длиннее 50 символов.");
            } else {
                nickname = trimmed;
            }
        }

        PlayerResult result = new PlayerResult(nickname, game.getAttempts().size(), game.hasUsedHint());
        PlayerStats saved;
        try {
            saved = client.sendResult(result);
        } catch (IOException e) {
            out.println("Не удалось отправить результат на сервер статистики: " + e.getMessage());
            log.println("Ошибка отправки результата на сервер статистики: " + e.getMessage());
            return;
        } catch (RuntimeException e) {
            out.println("Сервер статистики вернул некорректный ответ: " + e.getMessage());
            log.println("Некорректный ответ сервера при отправке результата: " + e.getMessage());
            return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            out.println("Отправка статистики прервана.");
            log.println("Отправка статистики прервана");
            return;
        }
        out.println("Результат сохранён на сервере: " + saved.getNickname() + ", побед: " + saved.getWins() + ".");
        try {
            StatisticsResponse leaderboard = client.getLeaderboard(nickname);
            printLeaderboard(leaderboard, out);
        } catch (IOException e) {
            out.println("Не удалось получить рейтинг с сервера статистики: " + e.getMessage());
            log.println("Ошибка получения рейтинга с сервера статистики: " + e.getMessage());
        } catch (RuntimeException e) {
            out.println("Сервер статистики вернул некорректный рейтинг: " + e.getMessage());
            log.println("Некорректный ответ сервера при получении рейтинга: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            out.println("Получение рейтинга прервано.");
            log.println("Получение рейтинга прервано");
        }
    }

    static void printLeaderboard(StatisticsResponse leaderboard, PrintWriter out) {
        Objects.requireNonNull(leaderboard, "leaderboard");
        Objects.requireNonNull(out, "out");
        out.println("Топ-10 игроков по числу побед:");
        List<PlayerStats> top = leaderboard.getTop();
        if (top == null || top.isEmpty()) {
            out.println("  Пока нет результатов.");
        } else {
            for (int i = 0; i < top.size(); i++) {
                PlayerStats stats = top.get(i);
                out.println("  " + (i + 1) + ". " + stats.getNickname()
                        + " — побед: " + stats.getWins()
                        + ", лучший результат: " + stats.getBestAttempts() + " попыт."
                        + ", с подсказками: " + stats.getHintsUsed() + ".");
            }
        }
        StatisticsResponse.PlayerView player = leaderboard.getPlayer();
        if (player != null) {
            out.println("Ваше достижение: " + player.getNickname()
                    + " — " + (player.isInTop() ? "в топ-10" : "вне топ-10")
                    + ", место: " + player.getRank()
                    + ", побед: " + player.getWins()
                    + ", лучший результат: " + player.getBestAttempts() + " попыт."
                    + ", с подсказками: " + player.getHintsUsed() + ".");
        }
    }

    private static void logError(PrintWriter log, Throwable error) {
        log.println("Ошибка: " + error.getMessage());
        error.printStackTrace(log);
    }
}
