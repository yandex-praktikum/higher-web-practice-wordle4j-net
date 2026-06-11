package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.WordleGameException;
import ru.yandex.practicum.exceptions.WordleNotGameException;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Scanner;

/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try (PrintWriter logWriter = new PrintWriter(new FileWriter("game.log", true))) {
            logWriter.println("\n НАЧАЛО ИГРЫ В СЛОВА");

            WordleDictionaryLoader wordleDictionaryLoader = new WordleDictionaryLoader();

            WordleDictionary dictionary = wordleDictionaryLoader.readWordsFromFile("words_ru.txt");
            logWriter.println("Словарь успешно загружен.");

            WordleGame game = new WordleGame(dictionary, logWriter);

            System.out.println("У вас есть 6 попыток для отгадывания слова");
            System.out.println("Загаданное слово состоит из 5 русских букв");
            System.out.println("Для получения подсказки нажмите Enter");

            while (game.getSteps() > 0) {
                int currentAttempt = 7 - game.getSteps();
                System.out.print("\n Попытка " + currentAttempt + "/6. Введите слово: ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    String hint = game.getHelp();
                    System.out.println(" Подсказка - Попробуйте слово \"" + hint + "\"");
                    input = hint;
                }

                try {
                    String resultPattern = game.guess(input);
                    System.out.println(resultPattern);

                    if (resultPattern.equals("+++++")) {
                        System.out.println("\n Вы успешно отгадали загаданное слово за " + (6 - game.getSteps()) + " попыток");
                        logWriter.println("Игрок отгадал слово");

                        System.out.print("Для записи в таблицу рекордов нужно ваше имя");
                        String nickname = scanner.nextLine().trim();
                        if (nickname.isEmpty()) {
                            nickname = "Пользователь";
                        }

                        try {
                            sendStatsToServer(nickname, (7 - game.getSteps()), true);
                            loadAndShowTop10();
                        } catch (Exception e) {
                            System.out.println("\n Статистика недоступна: " + e.getMessage());
                        }
                        return;
                    }
                } catch (WordleGameException e) {
                    System.out.println(e.getMessage());
                }
            }

            System.out.println("\n Попытки закончились, вы проиграли.");
            System.out.println("Загаданное слово было: \"" + game.getAnswer() + "\"");
            logWriter.println("Игрок проиграл.");

        } catch (IOException e) {
            throw new WordleNotGameException("Ошибка работы с файлами");
        } catch (Exception e) {
            throw new WordleNotGameException("Произошел непредвиденный сбой");
        }
    }

    private static void sendStatsToServer(String nickname, int steps, boolean usedHints) {
        try {
            java.net.URL url = new java.net.URL("http://localhost:8080/stats");
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setDoOutput(true);

            String jsonPayload = String.format("{\"nickname\":\"%s\",\"totalSteps\":%d,\"usedHints\":%b}",
                    nickname, steps, usedHints);

            try (java.io.OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            if (code == 200) {
                System.out.println("Статистика успешно отправлена на сервер!");
            } else {
                throw new WordleNotGameException("Сервер вернул ошибку при сохранении статистики");
            }
            conn.disconnect();
        } catch (Exception e) {
            throw new WordleNotGameException("Не удалось установить соединение с сервером.");
        }
    }

    private static void loadAndShowTop10() {
        try {
            java.net.URL url = new java.net.URL("http://localhost:8080/stats");
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int code = conn.getResponseCode();
            if (code == 200) {
                System.out.println("\n Спиосок Топ 10 игроков");

                try (java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
                    String line;
                    int rank = 1;
                    while ((line = br.readLine()) != null) {
                        if (line.contains("{") && line.contains("}")) {

                            int nickIdx = line.indexOf("\"nickname\":\"") + 12;
                            int nickEnd = line.indexOf("\"", nickIdx);
                            String name = line.substring(nickIdx, nickEnd);

                            int winsIdx = line.indexOf("\"winsCount\":") + 12;
                            int winsEnd = line.indexOf("}", winsIdx);

                            int commaIdx = line.indexOf(",", winsIdx);
                            if (commaIdx != -1) {
                                winsEnd = Math.min(winsEnd, commaIdx);
                            }

                            String wins = line.substring(winsIdx, winsEnd).trim();

                            System.out.printf("%d. %s — Побед: %s\n", rank++, name, wins);
                        }
                    }
                }
            } else {
                System.out.println("Ошибка: " + code);
            }
            conn.disconnect();
        } catch (Exception e) {
            throw new WordleGameException("Не удалось загрузить таблицу рекордов.");
        }
    }
}
