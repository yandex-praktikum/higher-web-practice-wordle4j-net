package ru.yandex.practicum.game;

import lombok.extern.slf4j.Slf4j;
import ru.yandex.practicum.exceptions.DictionaryLoadException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

@Slf4j
public class WordleDictionaryLoader {
    public static final int WORD_LENGTH = 5;

    public static WordleDictionary loadDictionary(String filename) throws DictionaryLoadException {
        Set<String> words = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename, StandardCharsets.UTF_8))) {
            while (reader.ready()) {
                String line = reader.readLine();
                String normalized = normalize(line);
                if (normalized.length() == WORD_LENGTH) {
                    words.add(normalized);
                }
            }
        } catch (IOException e) {
            log.error("Ошибка чтения файла словаря: {}", e.getMessage());
            throw new DictionaryLoadException("Не удалось загрузить словарь", e);
        }
        if (words.isEmpty()) {
            log.error("Словарь пуст или не содержит слов длиной " + WORD_LENGTH);
            throw new DictionaryLoadException("Словарь не содержит подходящих слов");
        }
        log.info("Загружено слов: {}", words.size());
        return new WordleDictionary(words);
    }

    public static String normalize(String word) {
        return word.toLowerCase()
                .replace('ё', 'е')
                .trim();
    }
}
