package ru.yandex.practicum;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Открывает журнал работы программы в UTF-8.
 */
public final class WordleLog {

    private WordleLog() {
    }

    public static PrintWriter open(String fileName) throws LogFileException {
        if (fileName == null || fileName.isBlank()) {
            throw new LogFileException("Не указан путь к лог-файлу");
        }
        try {
            BufferedWriter writer = Files.newBufferedWriter(
                    Path.of(fileName),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            );
            return new PrintWriter(writer, true);
        } catch (IOException | RuntimeException e) {
            throw new LogFileException("Не удалось открыть лог-файл " + fileName + ": " + e.getMessage(), e);
        }
    }
}
