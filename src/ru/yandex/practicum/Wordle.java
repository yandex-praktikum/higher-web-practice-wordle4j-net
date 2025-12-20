package ru.yandex.practicum;

import ru.yandex.practicum.core.WordleGame;
import ru.yandex.practicum.exceptions.DictionaryNotFoundException;
import ru.yandex.practicum.exceptions.WordNotFoundException;
import ru.yandex.practicum.io.input.LocalFileDictionaryLoader;
import ru.yandex.practicum.model.GameResult;
import ru.yandex.practicum.repository.WordleDictionary;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Scanner;

public class Wordle {
    private static final String DICTIONARY_PATH = "words_ru.txt";
    private static final String LOG_PATH = "game.log";
    private static final int MAX_ATTEMPTS = 6;
    private static final String SERVER_URL = "http://localhost:8080";

    public static void main(String[] args) {
        try (PrintWriter logWriter = new PrintWriter(new FileWriter(LOG_PATH, true));
             Scanner scanner = new Scanner(System.in)) {

            logWriter.println("Запуск новой сессии игры");
            logWriter.flush();

            WordleDictionary dictionary = new WordleDictionary();
            LocalFileDictionaryLoader loader = new LocalFileDictionaryLoader(logWriter);

            try {
                loader.load(DICTIONARY_PATH, dictionary::addWord);
                logWriter.println("Словарь загружен: " + dictionary.getSize() + " слов");
            } catch (DictionaryNotFoundException e) {
                System.err.println("Файл словаря не найден: " + DICTIONARY_PATH);
                return;
            } catch (Exception e) {
                System.err.println("Ошибка при загрузке словаря: " + e.getMessage());
                logWriter.println("Критическая ошибка загрузки словаря: " + e.getMessage());
                e.printStackTrace(logWriter);
                return;
            }

            WordleGame game = new WordleGame(dictionary, logWriter);
            game.startNewGame();

            System.out.println("Угадайте слово из 5 букв за 6 попыток.");
            System.out.println("Для подсказки введите пустую строку (Enter).");

            boolean usedHints = false;

            while (!game.isGameEnded()) {
                System.out.println("\nПопыток осталось: " + game.getAttemptsLeft());
                System.out.print("Введите слово: ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    String hint = game.getHint();
                    System.out.println("Подсказка: " + hint);
                    usedHints = true;
                    continue;
                }

                try {
                    String mask = game.guessLetter(input);
                    System.out.println(input + "\n" + mask);
                } catch (IllegalArgumentException | WordNotFoundException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }

            if (game.isWin()) {
                int attemptsUsed = MAX_ATTEMPTS - game.getAttemptsLeft();
                System.out.println("\nВы угадали слово \"" + game.getHiddenWord() + "\" за " + attemptsUsed + " попыток!");

                System.out.print("Введите ваш никнейм для таблицы лидеров (или Enter для анонимной записи): ");
                String nickname = scanner.nextLine().trim();
                if (nickname.isEmpty()) {
                    nickname = "Anonymous";
                }

                GameResult result = new GameResult(nickname, attemptsUsed, usedHints);

                sendStatsAndShowTop(result);
            } else {
                System.out.println("\nИгра окончена. Загаданное слово было: " + game.getHiddenWord());
            }

            logWriter.println("Игра закончена");
            logWriter.flush();
        } catch (IOException e) {
            System.err.println("Ошибка работы с логом: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void sendStatsAndShowTop(GameResult result) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(SERVER_URL + "/stats").toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");

            String json = mapper.writeValueAsString(result);
            connection.getOutputStream().write(json.getBytes());

            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                System.out.println("Статистика успешно отправлена!");
                connection = (HttpURLConnection) URI.create(SERVER_URL + "/top").toURL().openConnection();
                String topJson = new String(connection.getInputStream().readAllBytes());
                System.out.println("\nТоп-10 игроков:");
                System.out.println(topJson);
            } else {
                System.out.println("Ошибка отправки статистики (код: " + responseCode + ")");
            }
        } catch (Exception e) {
            System.out.println("Не удалось подключиться к серверу статистики: " + e.getMessage());
        }
    }
}