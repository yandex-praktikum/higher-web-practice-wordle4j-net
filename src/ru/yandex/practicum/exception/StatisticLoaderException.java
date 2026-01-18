package ru.yandex.practicum.exception;

import java.io.IOException;

public class StatisticLoaderException extends RuntimeException {

    public StatisticLoaderException(String message, IOException exception) {
        super(message, exception);
    }

    public StatisticLoaderException(String message) {
        super(message);
    }
}
