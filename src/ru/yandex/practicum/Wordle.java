package ru.yandex.practicum;

import ru.yandex.practicum.exception.DictionaryEmptyException;
import ru.yandex.practicum.exception.DictionaryFileNotFoundException;
import ru.yandex.practicum.exception.GameStateException;
import ru.yandex.practicum.exception.InvalidAlphabetException;
import ru.yandex.practicum.exception.InvalidWordLengthException;
import ru.yandex.practicum.exception.LogFileCreationException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/*
 * Главный класс: лог, словарь, игровой цикл, консоль, отправка статистики.
 */
public class Wordle {

    public static void main(String[] args) {
        try (PrintWriter log = createLogWriter(WordleConstants.LOG_FILE)) {
            try {
                runGame(log);
            } catch (DictionaryFileNotFoundException | DictionaryEmptyException e) {
                log.println("Ошибка словаря: " + e.getMessage());
                System.err.println("Ошибка словаря: " + e.getMessage());
            } catch (Exception e) {
                log.println("Непредвиденная ошибка: " + e.getMessage());
                e.printStackTrace(log);
                System.err.println("Непредвиденная ошибка: " + e.getMessage());
            }
        } catch (LogFileCreationException e) {
            System.err.println("Не удалось создать лог-файл: " + e.getMessage());
        }
    }

    static PrintWriter createLogWriter(String fileName) throws LogFileCreationException {
        try {
            return new PrintWriter(fileName, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new LogFileCreationException("Не удалось создать лог-файл: " + fileName, e);
        }
    }

    private static void runGame(PrintWriter log)
            throws DictionaryFileNotFoundException, DictionaryEmptyException,
            GameStateException, IOException {
        WordleDictionaryLoader dictionaryLoader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = dictionaryLoader.load(WordleConstants.DICTIONARY_FILE);
        WordleGame game = new WordleGame(dictionary, log);

        log.println("Игра Wordle запущена");
        System.out.println("Угадайте слово из 5 букв. У вас " + WordleConstants.MAX_STEPS + " попыток.");
        System.out.println("Пустой ввод — подсказка.");

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (!game.isFinished()) {
                System.out.print("> ");
                String input = scanner.nextLine();

                try {
                    if (input == null || input.isBlank()) {
                        String hint = game.makeHint();
                        System.out.println(hint);
                        continue;
                    }

                    String hint = game.makeMove(input);
                    System.out.println(hint);

                    if (game.isWon()) {
                        System.out.println("Поздравляем! Вы угадали слово!");
                        handleWin(scanner, game, log);
                        break;
                    }

                    if (game.isFinished()) {
                        System.out.println("Попытки закончились. Загаданное слово: " + game.getAnswer());
                        break;
                    }

                    System.out.println("Осталось попыток: " + game.getStepsLeft());
                } catch (InvalidWordLengthException e) {
                    System.out.println(e.getMessage());
                    log.println("Ошибка ввода: " + e.getMessage());
                } catch (InvalidAlphabetException e) {
                    System.out.println(e.getMessage());
                    log.println("Ошибка ввода: " + e.getMessage());
                } catch (WordNotFoundInDictionaryException e) {
                    System.out.println(e.getMessage());
                    log.println("Ошибка ввода: " + e.getMessage());
                } catch (GameStateException e) {
                    System.out.println(e.getMessage());
                    log.println("Ошибка игры: " + e.getMessage());
                }
            }
        }
    }

    private static void handleWin(Scanner scanner, WordleGame game, PrintWriter log) {
        System.out.print("Введите никнейм для статистики: ");
        String nickname = scanner.nextLine();
        if (nickname == null || nickname.isBlank()) {
            System.out.println("Никнейм не указан, статистика не отправлена.");
            return;
        }

        WordleHttpClient httpClient = new WordleHttpClient(log);
        try {
            httpClient.submitWin(nickname.trim(), game.getStepsUsed(), game.isHintsUsed());
            String topJson = httpClient.fetchTop(nickname.trim());
            printTop(topJson);
        } catch (IOException | InterruptedException e) {
            System.out.println("Не удалось отправить статистику: " + e.getMessage());
            log.println("Ошибка HTTP: " + e.getMessage());
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static void printTop(String topJson) {
        System.out.println("Топ игроков:");
        List<TopPlayerEntry> entries = JsonUtil.parseTopResponse(topJson);
        for (TopPlayerEntry entry : entries) {
            System.out.printf("%d. %s — побед: %d, последняя победа за %d шаг(ов), подсказки: %s%n",
                    entry.getRank(),
                    entry.getNickname(),
                    entry.getWins(),
                    entry.getLastSteps(),
                    entry.isUsedHints() ? "да" : "нет");
        }
    }
}
