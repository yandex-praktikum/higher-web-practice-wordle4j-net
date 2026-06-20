package ru.yandex.practicum;

import lombok.extern.slf4j.Slf4j;
import ru.yandex.practicum.exceptions.DictionaryLoadException;
import ru.yandex.practicum.exceptions.EmptyHintDictionaryException;
import ru.yandex.practicum.exceptions.WordLengthException;
import ru.yandex.practicum.exceptions.WordNotFoundException;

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
                System.out.println("Поздравляем, вы выйграли! "+
                        "Загаданное слово: \"" + game.getAnswer() + "\"");
            } else {
                System.out.println("Вы проиграли! "+
                        "Загаданное слово: \"" + game.getAnswer() + "\"");
            }
        } catch (DictionaryLoadException e) {
            throw new RuntimeException(e);
        }
    }
}
