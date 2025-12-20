package ru.yandex.practicum.io.input;

import ru.yandex.practicum.exceptions.DictionaryNotFoundException;
import ru.yandex.practicum.exceptions.DictionaryReadException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class LocalFileDictionaryLoader implements DictionaryLoader {
    private final PrintWriter logWriter;

    public LocalFileDictionaryLoader(PrintWriter logWriter) {
        this.logWriter = logWriter;
    }

    @Override
    public void load(String path, Consumer<String> lineProcessor) {
        File file = new File(path);

        if (!file.exists() || !file.isFile()) {
            String msg = "Ошибка: Файл словаря не найден по пути: " + path;
            logWriter.println(msg);
            logWriter.flush();
            throw new DictionaryNotFoundException(msg);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineProcessor.accept(line);
            }
        } catch (IOException e) {
            String msg = "Ошибка чтения файла словаря: " + e.getMessage();
            logWriter.println(msg);
            throw new DictionaryReadException(msg, e);
        }
    }
}
