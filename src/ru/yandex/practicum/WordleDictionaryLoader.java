package ru.yandex.practicum;

import ru.yandex.practicum.exception.WordleDictionaryLoadException;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;

import static ru.yandex.practicum.WordleGame.LENGTH_WORD;

/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
public class WordleDictionaryLoader {
    private final HashSet<String> dictionary;
    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.dictionary = new HashSet<>();
        this.log = log;
    }

    public WordleDictionary loadDictionary(File dictionary) throws FileNotFoundException {
        return loadDictionary(dictionary, StandardCharsets.UTF_8);
    }

    public WordleDictionary loadDictionary(File dictionary, Charset charset) throws FileNotFoundException {
        if (!dictionary.isFile()) {
            log.println("Не удалось найти файл для загрузки словаря");
            throw new FileNotFoundException();
        }

        try (FileReader fileReader = new FileReader(dictionary, charset); BufferedReader bufferedReader = new BufferedReader(fileReader)) {
            while (bufferedReader.ready()) {
                addWord(bufferedReader.readLine());
            }
            log.println("Загрузка прошла успешно");
        } catch (IOException e) {
            log.println("Не удалось прочитать файл " + dictionary.getName() + e.getMessage());
            throw new WordleDictionaryLoadException("Не удалось прочитать файл " + dictionary.getName(), e);
        }
        return new WordleDictionary(new ArrayList<>(this.dictionary), log);
    }

    public void addWord(String word) {
        if (word.length() == LENGTH_WORD)
            dictionary.add(word.replaceAll("ё", "е").toLowerCase());
    }

    public HashSet getDictionary() {
        return dictionary;
    }
}
