package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ru.yandex.practicum.exception.NotCorrectLengthException;
import ru.yandex.practicum.exception.UnlimitedException;
import ru.yandex.practicum.exception.WordNotFoundException;
import ru.yandex.practicum.exception.WordleDictionaryLoadException;
import ru.yandex.practicum.handlers.Statistic;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static ru.yandex.practicum.WordleGame.LENGTH_WORD;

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
    public static final String LOG_NAME = "log.txt";
    public static final String DICTIONARY = "words_ru.txt";
    public static final String URL = "http://localhost:8080/statistic";
    private PrintWriter log;
    private WordleGame wordleGame;

    public Wordle(WordleGame wordleGame, PrintWriter log) {
        this.log = log;
        this.wordleGame = wordleGame;
    }

    public static void main(String[] args) {
        try (FileWriter fileWriter = new FileWriter(LOG_NAME, StandardCharsets.UTF_8);
             PrintWriter log = new PrintWriter(fileWriter);
             BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            WordleDictionaryLoader wordleDictionaryLoader = new WordleDictionaryLoader(log);
            WordleDictionary wordleDictionary = wordleDictionaryLoader.loadDictionary(new File(DICTIONARY));
            WordleGame wordleGame = new WordleGame(wordleDictionary, log);
            Wordle wordle = new Wordle(wordleGame, log);
            wordle.run(reader);
        } catch (WordleDictionaryLoadException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void run(BufferedReader reader) throws IOException {
        System.out.println("Добро пожаловать в игру Wordle. \nПравила Wordle просты: у вас есть шесть попыток угадать " + "слово из пяти букв. После каждой попытки компьютер выдаст подсказку: +, если " + "буква на правильном месте; ^, если есть, но не там; -, если буквы в слове нет. Используйте " + "подсказки, чтобы сузить круг и угадать слово, пока не закончились попытки. ");
        System.out.println("Компьютер загадал слово. \nВаша попытка: ");
        log.println("Начало игры");
        while (true) {
            try {
                if (!checkAttempt(reader.readLine())) {
                    sendStatistic(reader);
                    break;
                }
            } catch (NotCorrectLengthException ex) {
                log.println("Длина слова должна быть " + LENGTH_WORD);
                System.out.println("Длина слова должна быть " + LENGTH_WORD);
            } catch (WordNotFoundException ex) {
                log.println("Такого слова не существует в словаре");
                System.out.println("Такого слова не существует в словаре");
            } catch (UnlimitedException ex) {
                log.println("Вы проиграли! Загаданное слово " + wordleGame.getAnswer());
                System.out.println("Вы проиграли! Загаданное слово " + wordleGame.getAnswer());
                break;
            }
        }
    }

    private void sendStatistic(BufferedReader reader) throws IOException {
        System.out.println("Желаете сохранить ваш рейтинг? Да / Нет");
        log.println("Запрос на сохранение рейтинга");
        if (checkAttempt(reader)) {
            log.println("Сохранение рейтинга на сервере");
            System.out.println("Ваш никнейм: ");
            String nickname = reader.readLine();
            log.println("Никнейм: "  + nickname);
            sendStatisticToServer(nickname);
            log.println("Получение статистики");
            getStatistic();
        }
    }

    private void getStatistic() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            URI url = URI.create(URL);
            HttpRequest request = HttpRequest.newBuilder().uri(url).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            List<Statistic> statistics = new Gson().fromJson(response.body(), new StatisticListTypeToken().getType());
            log.println("Получена статистика с сервера: " + statistics.toString());
            System.out.println("Топ 10 игроков: ");
            for (Statistic statistic : statistics) {
                System.out.println(statistic);
            }
        } catch (InterruptedException | IOException e) {
            log.println("Ошибка получения статистики с сервера: " + e.getMessage());
            System.out.println("Не удалось получить рейтинг.");
        }
    }

    private void sendStatisticToServer(String nickname) throws IOException {
        Statistic statistic = new Statistic(nickname, wordleGame.getSteps(), wordleGame.isHelp());
        String statisticJson = new Gson().toJson(statistic);
        try {
            HttpClient client = HttpClient.newHttpClient();
            URI url = URI.create(URL);
            HttpRequest request = HttpRequest.newBuilder().uri(url).POST(HttpRequest.BodyPublishers.ofString(statisticJson)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                log.println("Статистика: " + statisticJson);
                log.println("Отправлена статистика на сервер");
                System.out.println("Статистика успешно отправлена.");
            }
        } catch (InterruptedException e) {
            log.println("Ошибка отправки статистики на сервер: " + e.getMessage());
            System.out.println("Статистика не отправлена.");
        }
    }

    private boolean checkAttempt(BufferedReader reader) throws IOException {
        String answer = reader.readLine();
        if ("да".equalsIgnoreCase(answer)) {
            return true;
        } else if ("нет".equalsIgnoreCase(answer)) {
            return false;
        } else {
            return checkAttempt(reader);
        }
    }

    private boolean checkAttempt(String attempt) {
        log.println("Попытка пользователя: " + attempt);
        if (attempt.isBlank()) {
            attempt = wordleGame.getHelp();
            log.println("Пользователь запросил помощь: " + attempt);
            System.out.println(attempt);
            return checkAttempt(attempt);
        } else if (wordleGame.checkAttempt(attempt)) {
            System.out.println("Вы победили!");
            log.println("Пользователь победил");
            return false;
        } else {
            wordleGame.addAttempt(attempt);
            String clue = wordleGame.getClue(attempt);
            log.println("Подсказка: " + clue);
            System.out.println(clue);
            return true;
        }
    }

    class StatisticListTypeToken extends TypeToken<List<Statistic>> {}
}
