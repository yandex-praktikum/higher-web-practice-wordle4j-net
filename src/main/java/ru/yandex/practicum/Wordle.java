package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import ru.yandex.practicum.exceptions.EmptyHintDictionaryException;
import ru.yandex.practicum.exceptions.WordLengthException;
import ru.yandex.practicum.exceptions.WordNotFoundException;
import ru.yandex.practicum.game.WordleDictionary;
import ru.yandex.practicum.game.WordleDictionaryLoader;
import ru.yandex.practicum.game.WordleGame;
import ru.yandex.practicum.server.PlayerStatistics;
import ru.yandex.practicum.server.TopPlayerView;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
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
@Slf4j
public class Wordle {
    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String SERVER_URL = "http://localhost:8080/statistics";
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            WordleDictionary dictionary = WordleDictionaryLoader.loadDictionary(DICTIONARY_FILE);
            WordleGame game = new WordleGame(dictionary);
            System.out.println("Отгадайте слово из 5 букв за 6 попыток!");
            while (!game.isOver()) {
                System.out.println("Осталось попыток: " + game.getSteps());
                System.out.println("Введите слово из 5 букв:");
                try {
                    String word = scanner.nextLine();
                    if (word.isBlank()) {
                        word = game.getHint();
                        System.out.println("Запрошена подсказка:\n" + word);
                    }
                    System.out.println(game.checkWord(word));
                } catch (WordNotFoundException | WordLengthException | EmptyHintDictionaryException e) {
                    System.out.println(e.getMessage());
                }
            }
            if (game.isSuccess()) {
                System.out.println("Поздравляем, вы выйграли! " +
                        "Загаданное слово: \"" + game.getAnswer() + "\"");
                System.out.println("Введите свой никнейм для отправки статистики на сервер:");
                String nickname = scanner.nextLine();
                if (nickname.isBlank()) {
                    System.out.println("Никнейм не введен, статистика не отправлена");
                    return;
                }
                PlayerStatistics stat = game.getStatistics();
                sendStatistics(nickname, stat);
                getStatistics(nickname);
            } else {
                System.out.println("Вы проиграли! " +
                        "Загаданное слово: \"" + game.getAnswer() + "\"");
            }
        } catch (RuntimeException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static void sendStatistics(String nickname, PlayerStatistics stat) {
        log.info("Отправка результата игрока {} на сервер статистики", nickname);
        String json = gson.toJson(stat);
        // создаём HTTP-клиент и запрос
        try (HttpClient client = HttpClient.newHttpClient()) {
            StringBuilder uriBuilder = new StringBuilder()
                    .append(SERVER_URL)
                    .append("?")
                    .append("nickname=")
                    .append(nickname);
            URI url = URI.create(uriBuilder.toString());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(url)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                System.out.println("Статистика успешно загружена на сервер, " + nickname);
            } else {
                System.out.println("Что-то пошло не так. Сервер вернул код состояния: " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static void getStatistics(String nickname) {
        log.info("Запрос статистики с сервера");
        // создаём HTTP-клиент и запрос
        try (HttpClient client = HttpClient.newHttpClient()) {
            StringBuilder uriBuilder = new StringBuilder()
                    .append(SERVER_URL)
                    .append("?")
                    .append("nickname=")
                    .append(nickname);
            URI url = URI.create(uriBuilder.toString());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(url)
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonElement responseJson = JsonParser.parseString(response.body());
                List<TopPlayerView> parsedTop = gson.fromJson(responseJson, new TopPlayerViewListTypeToken().getType());
                System.out.println("Топ игроков сервера:");
                for (TopPlayerView player : parsedTop) {
                    System.out.println(player);
                }
            } else {
                System.out.println("Что-то пошло не так. Сервер вернул код состояния: " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    static class TopPlayerViewListTypeToken extends TypeToken<List<TopPlayerView>> {

    }
}


