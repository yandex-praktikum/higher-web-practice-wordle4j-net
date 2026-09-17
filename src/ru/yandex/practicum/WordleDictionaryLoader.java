package ru.yandex.practicum;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class WordleDictionaryLoader {

    public WordleDictionary loadDictionary(String fileName, PrintWriter log)
            throws DictionaryLoadException, EmptyDictionaryException {
        Set<String> uniqueWords = new LinkedHashSet<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String normalized = WordleDictionary.normalize(line.trim());
                if (normalized.length() == WordleDictionary.WORD_LENGTH
                        && normalized.matches("[а-я]{5}")) {
                    uniqueWords.add(normalized);
                }
            }
        } catch (IOException e) {
            log.println("Не удалось прочитать файл словаря " + fileName + ": " + e);
            throw new DictionaryLoadException("Не удалось загрузить словарь из файла: " + fileName, e);
        }

        if (uniqueWords.isEmpty()) {
            log.println("Словарь пуст после фильтрации файла " + fileName);
            throw new EmptyDictionaryException("В словаре не найдено ни одного слова из 5 букв");
        }

        log.println("Словарь загружен, слов: " + uniqueWords.size());
        return new WordleDictionary(new ArrayList<>(uniqueWords));
    }
}