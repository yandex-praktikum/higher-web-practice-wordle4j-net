package ru.yandex.practicum;

import ru.yandex.practicum.exception.SystemException;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WordleDictionaryLoader {

    public WordleDictionary load(String fileName) throws SystemException {
        List<String> words = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(fileName),
                        StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String word = normalize(line);

                if (word.length() == WordleDictionary.WORD_LENGTH) {
                    words.add(word);
                }
            }

        } catch (Exception e) {
            throw new SystemException("Ошибка загрузки словаря: " + fileName, e);
        }

        return new WordleDictionary(words);
    }

    /**
     * Нормализация:
     * - trim
     * - нижний регистр
     * - ё -> е
     */
    private String normalize(String word) {
        return word
                .trim()
                .toLowerCase()
                .replace('ё', 'е');
    }
}
