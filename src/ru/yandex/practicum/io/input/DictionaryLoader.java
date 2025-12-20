package ru.yandex.practicum.io.input;

import java.io.IOException;
import java.util.function.Consumer;

public interface DictionaryLoader {
    void load(String path, Consumer<String> lineConsumer) throws IOException;
}
