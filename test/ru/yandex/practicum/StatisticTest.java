package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.handlers.Statistic;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StatisticTest {
    @Test
    public void testMergeStatistic() {
        Statistic statistic1 = new Statistic();
        statistic1.setNickname("nick");
        statistic1.setAttempts(5);
        statistic1.setSteps(3);

        Statistic statistic2 = new Statistic();
        statistic2.setNickname("nick");
        statistic2.setSteps(2);

        statistic1.mergeStatistic(statistic2);
        assertEquals(6, statistic1.getAttempts());
        assertEquals(2, statistic1.getSteps());
    }

    @Test
    public void testMergeStepsStatistic() {
        Statistic statistic1 = new Statistic();
        statistic1.setNickname("nick");
        statistic1.setAttempts(5);
        statistic1.setSteps(3);

        Statistic statistic2 = new Statistic();
        statistic2.setNickname("nick");
        statistic2.setSteps(4);

        statistic1.mergeStatistic(statistic2);
        assertEquals(6, statistic1.getAttempts());
        assertEquals(3, statistic1.getSteps());
    }
}
