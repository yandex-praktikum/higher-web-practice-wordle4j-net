package ru.yandex.practicum;

import ch.qos.logback.classic.Logger;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import ru.yandex.practicum.exceptions.DictionaryLoadException;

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
        try {
            WordleDictionary dictionary = WordleDictionaryLoader.loadDictionary(DICTIONARY_FILE);
        } catch (DictionaryLoadException e) {
            throw new RuntimeException(e);
        }
    }
}
