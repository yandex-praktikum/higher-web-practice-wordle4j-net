package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Загружает словарь из UTF-8-файла и передаёт его в игровую модель.
 */
public class WordleDictionaryLoader {

    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = Objects.requireNonNull(log, "log");
    }

    public WordleDictionary load(String fileName) throws DictionaryLoadException {
        if (fileName == null || fileName.isBlank()) {
            throw new DictionaryLoadException("Не указан путь к файлу словаря");
        }
        Path path;
        try {
            path = Path.of(fileName);
        } catch (RuntimeException e) {
            throw new DictionaryLoadException("Некорректный путь к файлу словаря: " + fileName, e);
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            List<String> sourceWords = new ArrayList<>();
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
                        line = line.substring(1);
                    }
                    firstLine = false;
                }
                sourceWords.add(line);
            }
            if (sourceWords.isEmpty()) {
                throw new DictionaryLoadException("Файл словаря пуст: " + fileName);
            }
            WordleDictionary dictionary;
            try {
                dictionary = new WordleDictionary(sourceWords);
            } catch (IllegalArgumentException e) {
                throw new DictionaryLoadException("В словаре нет подходящих слов из пяти букв: " + fileName, e);
            }
            log.println("Словарь загружен: " + path + ", слов: " + dictionary.size());
            return dictionary;
        } catch (NoSuchFileException e) {
            throw new DictionaryLoadException("Файл словаря не найден: " + fileName, e);
        } catch (CharacterCodingException e) {
            throw new DictionaryLoadException("Файл словаря не является корректным UTF-8: " + fileName, e);
        } catch (IOException e) {
            throw new DictionaryLoadException("Не удалось прочитать файл словаря " + fileName + ": " + e.getMessage(), e);
        }
    }
}
