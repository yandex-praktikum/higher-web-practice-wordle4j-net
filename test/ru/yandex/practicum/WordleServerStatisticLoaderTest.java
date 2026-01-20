package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WordleServerStatisticLoaderTest {

    @TempDir
    Path tempDir;

    private Path testFile;
    private WordleServerStatisticLoader loader;

    @BeforeEach
    void setUp() throws IOException {
        testFile = tempDir.resolve("stats.txt");
        loader = new WordleServerStatisticLoader(testFile.toString());
    }

    @Test
    @DisplayName("Конструктор должен сохранять имя файла")
    void constructor_shouldSaveFileName() throws Exception {
        String fileName = "test_stats.txt";
        WordleServerStatisticLoader loader = new WordleServerStatisticLoader(fileName);

        // Проверяем через рефлексию
        var fileNameField = WordleServerStatisticLoader.class.getDeclaredField("fileName");
        fileNameField.setAccessible(true);
        String actualFileName = (String) fileNameField.get(loader);

        assertEquals(fileName, actualFileName);
    }

    @Test
    @DisplayName("load должен возвращать пустую карту если файла не существует")
    void load_shouldReturnEmptyMapWhenFileDoesNotExist() {
        Map<String, Integer> stats = loader.load();

        assertNotNull(stats);
        assertTrue(stats.isEmpty());
    }

    @Test
    @DisplayName("load должен возвращать пустую карту для пустого файла")
    void load_shouldReturnEmptyMapForEmptyFile() throws IOException {
        // Создаем пустой файл
        Files.createFile(testFile);

        Map<String, Integer> stats = loader.load();

        assertNotNull(stats);
        assertTrue(stats.isEmpty());
    }

    @Test
    @DisplayName("load должен загружать статистику из файла")
    void load_shouldLoadStatisticsFromFile() throws IOException {
        // Создаем файл с данными
        String fileContent = """
                player1:10
                player2:5
                player3:15
                """;
        Files.writeString(testFile, fileContent, StandardCharsets.UTF_8);

        Map<String, Integer> stats = loader.load();

        assertNotNull(stats);
        assertEquals(3, stats.size());
        assertEquals(10, stats.get("player1"));
        assertEquals(5, stats.get("player2"));
        assertEquals(15, stats.get("player3"));
    }

    @ParameterizedTest
    @CsvSource({
            "player1:10, player1, 10",
            "player with spaces:5, player with spaces, 5",
            "player-with-dashes:3, player-with-dashes, 3",
            "player_underscore:7, player_underscore, 7",
            "ИгрокКириллица:12, ИгрокКириллица, 12",
            "123player:8, 123player, 8"
    })
    @DisplayName("load должен корректно обрабатывать различные форматы никнеймов")
    void load_shouldHandleVariousNicknameFormats(String line, String expectedNickname, int expectedWins) throws IOException {
        Files.writeString(testFile, line, StandardCharsets.UTF_8);

        Map<String, Integer> stats = loader.load();

        assertEquals(1, stats.size());
        assertTrue(stats.containsKey(expectedNickname));
        assertEquals(expectedWins, stats.get(expectedNickname));
    }

    @Test
    @DisplayName("load должен корректно обрабатывать пустые строки и пробелы")
    void load_shouldHandleEmptyLinesAndWhitespace() throws IOException {
        String fileContent = """
                player1:10
                
                player2:5
                
                player3:15
                """;
        Files.writeString(testFile, fileContent, StandardCharsets.UTF_8);

        Map<String, Integer> stats = loader.load();

        assertEquals(3, stats.size());
        assertEquals(10, stats.get("player1"));
        assertEquals(5, stats.get("player2"));
        assertEquals(15, stats.get("player3"));
    }

    @Test
    @DisplayName("load должен корректно обрабатывать большие числа")
    void load_shouldHandleLargeNumbers() throws IOException {
        String fileContent = """
                player1:999999
                player2:0
                player3:-1
                """;
        Files.writeString(testFile, fileContent, StandardCharsets.UTF_8);

        Map<String, Integer> stats = loader.load();

        assertEquals(3, stats.size());
        assertEquals(999999, stats.get("player1"));
        assertEquals(0, stats.get("player2"));
        assertEquals(-1, stats.get("player3"));
    }

    @Test
    @DisplayName("load должен корректно обрабатывать UTF-8 символы")
    void load_shouldHandleUtf8Characters() throws IOException {
        String fileContent = """
                Игрок1:10
                🎮Игрок:5
                玩家:15
                プレイヤー:20
                """;
        Files.writeString(testFile, fileContent, StandardCharsets.UTF_8);

        Map<String, Integer> stats = loader.load();

        assertEquals(4, stats.size());
        assertEquals(10, stats.get("Игрок1"));
        assertEquals(5, stats.get("🎮Игрок"));
        assertEquals(15, stats.get("玩家"));
        assertEquals(20, stats.get("プレイヤー"));
    }

    @Test
    @DisplayName("save должен сохранять статистику в файл")
    void save_shouldSaveStatisticsToFile() throws IOException {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("player1", 10);
        stats.put("player2", 5);
        stats.put("player3", 15);

        loader.save(stats);

        // Проверяем содержимое файла
        String fileContent = Files.readString(testFile, StandardCharsets.UTF_8);
        String[] lines = fileContent.split("\n");

        assertEquals(3, lines.length);

        // Проверяем что все записи сохранены
        assertTrue(fileContent.contains("player1:10"));
        assertTrue(fileContent.contains("player2:5"));
        assertTrue(fileContent.contains("player3:15"));
    }

    @Test
    @DisplayName("save должен перезаписывать существующий файл")
    void save_shouldOverwriteExistingFile() throws IOException {
        // Создаем исходный файл
        String initialContent = "oldPlayer:10\n";
        Files.writeString(testFile, initialContent, StandardCharsets.UTF_8);

        // Сохраняем новую статистику
        Map<String, Integer> newStats = new HashMap<>();
        newStats.put("newPlayer", 20);
        loader.save(newStats);

        // Проверяем что старый контент удален
        String fileContent = Files.readString(testFile, StandardCharsets.UTF_8);
        assertFalse(fileContent.contains("oldPlayer"));
        assertTrue(fileContent.contains("newPlayer:20"));
    }

    @Test
    @DisplayName("save должен сохранять пустую карту как пустой файл")
    void save_shouldSaveEmptyMapAsEmptyFile() throws IOException {
        Map<String, Integer> emptyStats = new HashMap<>();
        loader.save(emptyStats);

        String fileContent = Files.readString(testFile, StandardCharsets.UTF_8);
        assertEquals("", fileContent.trim());
    }

    @Test
    @DisplayName("save должен сохранять статистику с различными форматами никнеймов")
    void save_shouldSaveStatisticsWithVariousNicknameFormats() throws IOException {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("player with spaces", 10);
        stats.put("player-with-dashes", 5);
        stats.put("player_underscore", 7);
        stats.put("ИгрокКириллица", 12);
        stats.put("🎮Игрок", 3);
        stats.put("123player", 8);

        loader.save(stats);

        String fileContent = Files.readString(testFile, StandardCharsets.UTF_8);

        // Проверяем что все никнеймы сохранены
        assertTrue(fileContent.contains("player with spaces:10"));
        assertTrue(fileContent.contains("player-with-dashes:5"));
        assertTrue(fileContent.contains("player_underscore:7"));
        assertTrue(fileContent.contains("ИгрокКириллица:12"));
        assertTrue(fileContent.contains("🎮Игрок:3"));
        assertTrue(fileContent.contains("123player:8"));
    }

    @Test
    @DisplayName("save должен корректно сохранять отрицательные числа и ноль")
    void save_shouldSaveNegativeNumbersAndZero() throws IOException {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("player1", 0);
        stats.put("player2", -1);
        stats.put("player3", -999);

        loader.save(stats);

        String fileContent = Files.readString(testFile, StandardCharsets.UTF_8);

        assertTrue(fileContent.contains("player1:0"));
        assertTrue(fileContent.contains("player2:-1"));
        assertTrue(fileContent.contains("player3:-999"));
    }

    @Test
    @DisplayName("save должен выбрасывать RuntimeException при ошибке записи")
    void save_shouldThrowRuntimeExceptionOnWriteError() {
        // Создаем loader с путем к директории (не к файлу)
        Path directoryPath = tempDir.resolve("directory");
        try {
            Files.createDirectory(directoryPath);
        } catch (IOException e) {
            fail("Не удалось создать директорию");
        }

        WordleServerStatisticLoader invalidLoader =
                new WordleServerStatisticLoader(directoryPath.toString());

        Map<String, Integer> stats = new HashMap<>();
        stats.put("player1", 10);

        // Попытка записать в директорию должна вызвать исключение
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> invalidLoader.save(stats));

        assertEquals("Ошибка сохранения статистики", exception.getMessage());
        assertNotNull(exception.getCause());
    }

    @Test
    @DisplayName("load и save должны работать согласованно")
    void loadAndSave_shouldWorkConsistently() throws IOException {
        // Исходная статистика
        Map<String, Integer> originalStats = new HashMap<>();
        originalStats.put("player1", 10);
        originalStats.put("player2", 5);
        originalStats.put("player3", 15);

        // Сохраняем
        loader.save(originalStats);

        // Загружаем обратно
        Map<String, Integer> loadedStats = loader.load();

        // Проверяем что загруженная статистика совпадает с исходной
        assertEquals(originalStats.size(), loadedStats.size());
        assertEquals(originalStats.get("player1"), loadedStats.get("player1"));
        assertEquals(originalStats.get("player2"), loadedStats.get("player2"));
        assertEquals(originalStats.get("player3"), loadedStats.get("player3"));
    }

    @Test
    @DisplayName("Несколько вызовов save должны корректно перезаписывать файл")
    void multipleSaveCalls_shouldOverwriteFileCorrectly() throws IOException {
        // Первое сохранение
        Map<String, Integer> stats1 = new HashMap<>();
        stats1.put("player1", 10);
        stats1.put("player2", 5);
        loader.save(stats1);

        String content1 = Files.readString(testFile, StandardCharsets.UTF_8);
        assertTrue(content1.contains("player1:10"));
        assertTrue(content1.contains("player2:5"));
        assertEquals(2, content1.trim().split("\n").length);

        // Второе сохранение с другими данными
        Map<String, Integer> stats2 = new HashMap<>();
        stats2.put("player3", 15);
        stats2.put("player4", 20);
        loader.save(stats2);

        String content2 = Files.readString(testFile, StandardCharsets.UTF_8);
        assertFalse(content2.contains("player1"));
        assertFalse(content2.contains("player2"));
        assertTrue(content2.contains("player3:15"));
        assertTrue(content2.contains("player4:20"));
        assertEquals(2, content2.trim().split("\n").length);
    }

    @Test
    @DisplayName("load должен корректно обрабатывать файл с переносами строк в Windows и Unix стиле")
    void load_shouldHandleDifferentLineEndings() throws IOException {
        // Тестируем разные стили переноса строк
        String[] lineEndings = {"\n", "\r\n", "\r"};

        for (String lineEnding : lineEndings) {
            String fileContent = "player1:10" + lineEnding + "player2:5" + lineEnding + "player3:15";
            Files.writeString(testFile, fileContent, StandardCharsets.UTF_8);

            Map<String, Integer> stats = loader.load();

            assertEquals(3, stats.size());
            assertEquals(10, stats.get("player1"));
            assertEquals(5, stats.get("player2"));
            assertEquals(15, stats.get("player3"));
        }
    }

    @Test
    @DisplayName("load должен игнорировать лишние двоеточия в строке")
    void load_shouldIgnoreExtraColonsInLine() throws IOException {
        String fileContent = """
                player1:10:extra
                player2:5
                player:with:many:colons:3
                """;
        Files.writeString(testFile, fileContent, StandardCharsets.UTF_8);

        Map<String, Integer> stats = loader.load();

        // Строка с одним двоеточием должна загрузиться
        assertEquals(5, stats.get("player2"));

        // Строки с несколькими двоеточиями должны быть проигнорированы
        // (split(":") вернет больше 2 частей)
        assertNull(stats.get("player1"));
        assertNull(stats.get("player:with:many:colons"));
    }

    @Test
    @DisplayName("save должен корректно сохранять данные с пробелами в значениях")
    void save_shouldSaveDataWithSpacesInValues() throws IOException {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("  player1  ", 10); // никнейм с пробелами
        stats.put("player2", 20);

        loader.save(stats);

        String fileContent = Files.readString(testFile, StandardCharsets.UTF_8);

        // Пробелы в никнеймах должны сохраняться
        assertTrue(fileContent.contains("  player1  :10"));
        assertTrue(fileContent.contains("player2:20"));
    }
}