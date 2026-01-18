package ru.yandex.practicum;

import com.google.gson.Gson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.handlers.Statistic;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WordleServerStatisticLoaderTest {

    WordleServerStatisticLoader manager;
    Gson gson = WordleServer.getGson();
    File file;
    @BeforeEach
    public void setUp() throws IOException {
        file = File.createTempFile("statistic", ".txt");
        manager = new WordleServerStatisticLoader(file.toPath(), gson);
    }

    @Test
    public void testAddStatisticToEmptySet() {
        Statistic statistic1 = new Statistic("nick", 5, true);
        manager.addStatistic(statistic1);
        assertEquals(List.of(statistic1), manager.getStatistics());
    }
    @Test
    public void testAddStatisticToDoubleSet() {
        Statistic statistic1 = new Statistic("nick", 5, true);
        Statistic statistic2 = new Statistic("nick1", 5, true);
        statistic2.setAttempts(3);
        manager.addStatistic(statistic1);
        manager.addStatistic(statistic2);
        assertEquals(Arrays.asList(statistic2, statistic1), manager.getStatistics());
    }
    @Test
    public void testAddStatisticToMoreThan10Set() {
        Statistic statistic1 = new Statistic("nick", 5, true);
        Statistic statistic2 = new Statistic("nick1", 5, true, 2);
        Statistic statistic3 = new Statistic("nick2", 5, true, 3);
        Statistic statistic4 = new Statistic("nick3", 5, true, 4);
        Statistic statistic5 = new Statistic("nick4", 5, true, 5);
        Statistic statistic6 = new Statistic("nick5", 5, true, 6);
        Statistic statistic7 = new Statistic("nick6", 5, true, 7);
        Statistic statistic8 = new Statistic("nick7", 5, true, 8);
        Statistic statistic9 = new Statistic("nick8", 5, true, 9);
        Statistic statistic10 = new Statistic("nick9", 5, true, 10);
        Statistic statistic11 = new Statistic("nick10", 5, true, 11);
        manager.addStatistic(statistic1);
        manager.addStatistic(statistic2);
        manager.addStatistic(statistic3);
        manager.addStatistic(statistic4);
        manager.addStatistic(statistic5);
        manager.addStatistic(statistic6);
        manager.addStatistic(statistic7);
        manager.addStatistic(statistic8);
        manager.addStatistic(statistic9);
        manager.addStatistic(statistic10);
        manager.addStatistic(statistic11);
        assertEquals(Arrays.asList(statistic11, statistic10, statistic9, statistic8, statistic7,
                statistic6, statistic5, statistic4, statistic3, statistic2), manager.getStatistics());
    }

    @Test
    public void testCheckLoadFromFile() {
        Statistic statistic1 = new Statistic("nick", 5, true);
        Statistic statistic2 = new Statistic("nick1", 5, true, 3);
        manager.addStatistic(statistic1);
        manager.addStatistic(statistic2);

        WordleServerStatisticLoader manager2 = new WordleServerStatisticLoader(file.toPath(), gson);
        assertEquals(Arrays.asList(statistic2, statistic1), manager2.getStatistics());
    }
}
