package ru.yandex.practicum;

import ru.yandex.practicum.exception.DictionaryEmptyException;
import ru.yandex.practicum.exception.DictionaryFileNotFoundException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * Загрузчик словаря из файла: чтение UTF-8, отбор слов из 5 букв.
 */
public class WordleDictionaryLoader {

    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    public WordleDictionary load(String fileName)
            throws DictionaryFileNotFoundException, DictionaryEmptyException {
        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            throw new DictionaryFileNotFoundException("Файл словаря не найден: " + fileName);
        }

        List<String> gameWords = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String normalized = WordleDictionary.normalize(line);
                if (normalized.length() == WordleConstants.WORD_LENGTH
                        && WordleDictionary.isValidRussianWord(normalized)) {
                    gameWords.add(normalized);
                }
            }
        } catch (IOException e) {
            throw new DictionaryFileNotFoundException(
                    "Не удалось прочитать словарь: " + fileName, e);
        }

        log.println("Загружено слов для игры: " + gameWords.size());
        return new WordleDictionary(gameWords);
    }
}
