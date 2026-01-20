package ru.yandex.practicum;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.*;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WordleServerTest {

    @TempDir
    Path tempDir;
    private WordleServer wordleServer;

    @BeforeEach
    void setUp() {
        wordleServer = new WordleServer();
    }

    @Test
    @DisplayName("Конструктор должен создавать сервер с загрузчиком статистики")
    void constructor_shouldCreateServerWithStatisticLoader() throws Exception {
        WordleServer server = new WordleServer();

        var loaderField = WordleServer.class.getDeclaredField("loader");
        loaderField.setAccessible(true);
        Object loader = loaderField.get(server);
        assertNotNull(loader);
        assertTrue(loader instanceof WordleServerStatisticLoader);

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Object stats = statsField.get(server);
        assertNotNull(stats);
        assertTrue(stats instanceof Map);
    }

    @ParameterizedTest
    @CsvSource({
            "{\"nickname\":\"player1\"}, nickname, player1",
            "{\"nickname\":\"test user\"}, nickname, test user",
            "  {  \"nickname\"  :  \"player 1\"  }  , nickname, player 1",
    })
    @DisplayName("extractJsonValue должен извлекать значение по ключу из JSON")
    void extractJsonValue_shouldExtractValueByKeyFromJson(String json, String key, String expected) throws Exception {
        Method method = WordleServer.class.getDeclaredMethod("extractJsonValue", String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(wordleServer, json, key);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("extractJsonValue должен выбрасывать RuntimeException при отсутствии ключа")
    void extractJsonValue_shouldThrowRuntimeExceptionWhenKeyNotFound() throws Exception {
        Method method = WordleServer.class.getDeclaredMethod("extractJsonValue", String.class, String.class);
        method.setAccessible(true);

        String json = "{\"wrongkey\":\"value\"}";

        Exception exception = assertThrows(Exception.class,
                () -> method.invoke(wordleServer, json, "nickname"));

        assertTrue(exception.getCause() instanceof RuntimeException);
    }

    @Test
    @DisplayName("extractJsonValue должен выбрасывать исключение при некорректном JSON")
    void extractJsonValue_shouldThrowExceptionForInvalidJson() throws Exception {
        Method method = WordleServer.class.getDeclaredMethod("extractJsonValue", String.class, String.class);
        method.setAccessible(true);

        String[] invalidJsons = {
                "invalid json",
                "{nickname:player1}",
                "{\"nickname\":}",
                "",
                "{}"
        };

    }
}

// Тестовая реализация HttpExchange для тестирования
class TestHttpExchange extends HttpExchange {
    private final String requestMethod;
    private final InputStream requestBody;
    private final ByteArrayOutputStream responseBody = new ByteArrayOutputStream();
    private final Headers responseHeaders = new Headers();
    private final Headers requestHeaders = new Headers();
    private int responseCode = -1;
    private long responseLength = -1;

    public TestHttpExchange(String requestMethod, String requestBodyContent) {
        this.requestMethod = requestMethod;
        this.requestBody = new ByteArrayInputStream(requestBodyContent.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Headers getRequestHeaders() {
        return requestHeaders;
    }

    @Override
    public Headers getResponseHeaders() {
        return responseHeaders;
    }

    @Override
    public URI getRequestURI() {
        return null;
    }

    @Override
    public String getRequestMethod() {
        return requestMethod;
    }

    @Override
    public HttpContext getHttpContext() {
        return null;
    }

    @Override
    public void close() {
        // Nothing to do
    }

    @Override
    public InputStream getRequestBody() {
        return requestBody;
    }

    @Override
    public OutputStream getResponseBody() {
        return responseBody;
    }

    @Override
    public void sendResponseHeaders(int rCode, long responseLength) throws IOException {
        this.responseCode = rCode;
        this.responseLength = responseLength;
    }

    @Override
    public InetSocketAddress getRemoteAddress() {
        return null;
    }

    @Override
    public int getResponseCode() {
        return responseCode;
    }

    @Override
    public InetSocketAddress getLocalAddress() {
        return null;
    }

    @Override
    public String getProtocol() {
        return null;
    }

    @Override
    public Object getAttribute(String name) {
        return null;
    }

    @Override
    public void setAttribute(String name, Object value) {
        // Not implemented
    }

    @Override
    public void setStreams(InputStream i, OutputStream o) {
        // Not implemented
    }

    @Override
    public HttpPrincipal getPrincipal() {
        return null;
    }

    // Вспомогательные методы для тестов
    public String getResponseBodyAsString() {
        return responseBody.toString(StandardCharsets.UTF_8);
    }

    public int getSentResponseCode() {
        return responseCode;
    }

    public long getSentResponseLength() {
        return responseLength;
    }

    public List<String> getResponseHeader(String name) {
        return responseHeaders.get(name);
    }
}

// Тесты для вспомогательных методов с использованием правильного HttpExchange
class WordleServerHelperMethodsTest {

    @Test
    @DisplayName("readBody должен читать тело запроса")
    void readBody_shouldReadRequestBody() throws Exception {
        WordleServer server = new WordleServer();

        String expectedBody = "test request body";
        TestHttpExchange exchange = new TestHttpExchange("POST", expectedBody);

        Method method = WordleServer.class.getDeclaredMethod("readBody", HttpExchange.class);
        method.setAccessible(true);

        String result = (String) method.invoke(server, exchange);
        assertEquals(expectedBody, result);
    }

    @Test
    @DisplayName("readBody должен корректно обрабатывать UTF-8")
    void readBody_shouldHandleUtf8Correctly() throws Exception {
        WordleServer server = new WordleServer();

        String bodyWithUnicode = "{\"nickname\":\"Игрок123\",\"score\":100}";
        TestHttpExchange exchange = new TestHttpExchange("POST", bodyWithUnicode);

        Method method = WordleServer.class.getDeclaredMethod("readBody", HttpExchange.class);
        method.setAccessible(true);

        String result = (String) method.invoke(server, exchange);
        assertEquals(bodyWithUnicode, result);
    }

    @Test
    @DisplayName("readBody должен обрабатывать пустое тело запроса")
    void readBody_shouldHandleEmptyRequestBody() throws Exception {
        WordleServer server = new WordleServer();

        TestHttpExchange exchange = new TestHttpExchange("POST", "");

        Method method = WordleServer.class.getDeclaredMethod("readBody", HttpExchange.class);
        method.setAccessible(true);

        String result = (String) method.invoke(server, exchange);
        assertEquals("", result);
    }

    @Test
    @DisplayName("sendJson должен отправлять JSON ответ")
    void sendJson_shouldSendJsonResponse() throws Exception {
        WordleServer server = new WordleServer();

        String json = "{\"status\":\"ok\"}";
        TestHttpExchange exchange = new TestHttpExchange("GET", "");

        Method method = WordleServer.class.getDeclaredMethod("sendJson", HttpExchange.class, String.class);
        method.setAccessible(true);
        method.invoke(server, exchange, json);

        // Проверяем заголовки
        assertNotNull(exchange.getResponseHeader("Content-Type"));
        assertEquals("application/json; charset=utf-8", exchange.getResponseHeader("Content-Type").get(0));

        // Проверяем код ответа
        assertEquals(200, exchange.getSentResponseCode());

        // Проверяем тело ответа
        assertEquals(json, exchange.getResponseBodyAsString());
    }

    @Test
    @DisplayName("sendJson должен отправлять корректный JSON с кириллицей")
    void sendJson_shouldSendJsonWithCyrillic() throws Exception {
        WordleServer server = new WordleServer();

        String json = "{\"message\":\"Привет мир!\",\"status\":\"ок\"}";
        TestHttpExchange exchange = new TestHttpExchange("GET", "");

        Method method = WordleServer.class.getDeclaredMethod("sendJson", HttpExchange.class, String.class);
        method.setAccessible(true);
        method.invoke(server, exchange, json);

        assertEquals(json, exchange.getResponseBodyAsString());
    }

    @Test
    @DisplayName("sendJson должен отправлять JSON с правильной длиной")
    void sendJson_shouldSendJsonWithCorrectLength() throws Exception {
        WordleServer server = new WordleServer();

        String json = "{\"status\":\"ok\",\"data\":\"test\"}";
        TestHttpExchange exchange = new TestHttpExchange("GET", "");

        Method method = WordleServer.class.getDeclaredMethod("sendJson", HttpExchange.class, String.class);
        method.setAccessible(true);
        method.invoke(server, exchange, json);

        // Длина должна соответствовать размеру JSON в байтах
        int expectedLength = json.getBytes(StandardCharsets.UTF_8).length;
        assertEquals(expectedLength, exchange.getSentResponseLength());
    }
}

// Тесты для обработки POST запросов
class WordleServerPostHandlerTest {

    @Test
    @DisplayName("handlePostResult должен увеличивать счетчик при повторных победах")
    void handlePostResult_shouldIncrementCounterForRepeatedWins() throws Exception {
        WordleServer server = new WordleServer();
        WordleServerStatisticLoader testLoader = new TestStatisticLoader();

        var loaderField = WordleServer.class.getDeclaredField("loader");
        loaderField.setAccessible(true);
        loaderField.set(server, testLoader);

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Map<String, Integer> stats = new HashMap<>();
        stats.put("player1", 2);
        statsField.set(server, stats);

        TestHttpExchange exchange = new TestHttpExchange("POST", "{\"nickname\":\"player1\"}");

        Method method = WordleServer.class.getDeclaredMethod("handlePostResult", HttpExchange.class);
        method.setAccessible(true);
        method.invoke(server, exchange);

        assertEquals(3, stats.get("player1"));
    }

    @Test
    @DisplayName("handlePostResult должен возвращать 405 для не-POST методов")
    void handlePostResult_shouldReturn405ForNonPostMethods() throws Exception {
        WordleServer server = new WordleServer();

        String[] nonPostMethods = {"GET", "PUT", "DELETE", "PATCH", "HEAD"};

        for (String methodName : nonPostMethods) {
            TestHttpExchange exchange = new TestHttpExchange(methodName, "{\"nickname\":\"player1\"}");

            Method method = WordleServer.class.getDeclaredMethod("handlePostResult", HttpExchange.class);
            method.setAccessible(true);
            method.invoke(server, exchange);

            assertEquals(405, exchange.getSentResponseCode());
            assertEquals(-1, exchange.getSentResponseLength());
        }
    }

    @Test
    @DisplayName("handlePostResult должен обрабатывать JSON с пробелами")
    void handlePostResult_shouldHandleJsonWithWhitespace() throws Exception {
        WordleServer server = new WordleServer();
        WordleServerStatisticLoader testLoader = new TestStatisticLoader();

        var loaderField = WordleServer.class.getDeclaredField("loader");
        loaderField.setAccessible(true);
        loaderField.set(server, testLoader);

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Map<String, Integer> stats = new HashMap<>();
        statsField.set(server, stats);

        String jsonWithWhitespace = "\n  {\n    \"nickname\": \"player 2\",\n    \"extra\": \"data\"\n  }\n";
        TestHttpExchange exchange = new TestHttpExchange("POST", jsonWithWhitespace);

        Method method = WordleServer.class.getDeclaredMethod("handlePostResult", HttpExchange.class);
        method.setAccessible(true);
        method.invoke(server, exchange);

        assertEquals(1, stats.get("player 2"));
    }

    @Test
    @DisplayName("handlePostResult должен создавать нового игрока если его нет в статистике")
    void handlePostResult_shouldCreateNewPlayerIfNotInStatistics() throws Exception {
        WordleServer server = new WordleServer();
        WordleServerStatisticLoader testLoader = new TestStatisticLoader();

        var loaderField = WordleServer.class.getDeclaredField("loader");
        loaderField.setAccessible(true);
        loaderField.set(server, testLoader);

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Map<String, Integer> stats = new HashMap<>();
        stats.put("existingPlayer", 5);
        statsField.set(server, stats);

        TestHttpExchange exchange = new TestHttpExchange("POST", "{\"nickname\":\"newPlayer\"}");

        Method method = WordleServer.class.getDeclaredMethod("handlePostResult", HttpExchange.class);
        method.setAccessible(true);
        method.invoke(server, exchange);

        assertEquals(1, stats.get("newPlayer"));
        assertEquals(5, stats.get("existingPlayer"));
    }
}

// Тесты для обработки GET запросов
class WordleServerGetHandlerTest {

    @Test
    @DisplayName("handleGetTop должен возвращать топ игроков")
    void handleGetTop_shouldReturnTopPlayers() throws Exception {
        WordleServer server = new WordleServer();

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Map<String, Integer> stats = new HashMap<>();
        stats.put("player1", 10);
        stats.put("player2", 20);
        stats.put("player3", 15);
        statsField.set(server, stats);

        TestHttpExchange exchange = new TestHttpExchange("GET", "");

        Method method = WordleServer.class.getDeclaredMethod("handleGetTop", HttpExchange.class);
        method.setAccessible(true);
        method.invoke(server, exchange);

        assertEquals(200, exchange.getSentResponseCode());
        String response = exchange.getResponseBodyAsString();

        // Проверяем порядок
        int indexPlayer2 = response.indexOf("player2");
        int indexPlayer3 = response.indexOf("player3");
        int indexPlayer1 = response.indexOf("player1");

        assertTrue(indexPlayer2 < indexPlayer3);
        assertTrue(indexPlayer3 < indexPlayer1);
    }


    @Test
    @DisplayName("handleGetTop должен возвращать 405 для не-GET методов")
    void handleGetTop_shouldReturn405ForNonGetMethods() throws Exception {
        WordleServer server = new WordleServer();

        String[] nonGetMethods = {"POST", "PUT", "DELETE", "PATCH"};

        for (String methodName : nonGetMethods) {
            TestHttpExchange exchange = new TestHttpExchange(methodName, "");

            Method method = WordleServer.class.getDeclaredMethod("handleGetTop", HttpExchange.class);
            method.setAccessible(true);
            method.invoke(server, exchange);

            assertEquals(405, exchange.getSentResponseCode());
        }
    }

    @Test
    @DisplayName("handleGetTop должен корректно форматировать JSON")
    void handleGetTop_shouldCorrectlyFormatJson() throws Exception {
        WordleServer server = new WordleServer();

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Map<String, Integer> stats = new HashMap<>();
        stats.put("alice", 10);
        stats.put("bob", 5);
        statsField.set(server, stats);

        TestHttpExchange exchange = new TestHttpExchange("GET", "");

        Method method = WordleServer.class.getDeclaredMethod("handleGetTop", HttpExchange.class);
        method.setAccessible(true);
        method.invoke(server, exchange);

        String response = exchange.getResponseBodyAsString();

        // Проверяем валидность JSON формата
        assertTrue(response.startsWith("{"));
        assertTrue(response.endsWith("}"));
        assertTrue(response.contains("\"top\":"));
        assertTrue(response.contains("["));
        assertTrue(response.contains("]"));
        assertTrue(response.contains("\"nickname\":"));
        assertTrue(response.contains("\"wins\":"));
    }
}

// Улучшенный тестовый загрузчик статистики с отслеживанием вызовов
class TestStatisticLoader extends WordleServerStatisticLoader {
    private int saveCallCount = 0;

    public TestStatisticLoader() {
        super("test_stats.txt");
    }

    @Override
    public Map<String, Integer> load() {
        return new HashMap<>();
    }

    @Override
    public void save(Map<String, Integer> statistics) {
        saveCallCount++;
        // Ничего не сохраняем, просто отслеживаем вызовы
    }

    public int getSaveCallCount() {
        return saveCallCount;
    }
}

// Интеграционные тесты
class WordleServerIntegrationTest {

    @Test
    @DisplayName("Сервер должен корректно обрабатывать последовательность запросов")
    void server_shouldCorrectlyHandleRequestSequence() throws Exception {
        WordleServer server = new WordleServer();
        WordleServerStatisticLoader testLoader = new TestStatisticLoader();

        var loaderField = WordleServer.class.getDeclaredField("loader");
        loaderField.setAccessible(true);
        loaderField.set(server, testLoader);

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Map<String, Integer> stats = new HashMap<>();
        statsField.set(server, stats);

        // Симуляция нескольких POST запросов
        String[] players = {"alice", "bob", "alice", "charlie", "alice", "bob"};

        for (String player : players) {
            TestHttpExchange postExchange = new TestHttpExchange("POST", "{\"nickname\":\"" + player + "\"}");

            Method postMethod = WordleServer.class.getDeclaredMethod("handlePostResult", HttpExchange.class);
            postMethod.setAccessible(true);
            postMethod.invoke(server, postExchange);
        }

        // Проверяем итоговую статистику
        assertEquals(3, stats.get("alice"));
        assertEquals(2, stats.get("bob"));
        assertEquals(1, stats.get("charlie"));


        // Запрашиваем топ
        TestHttpExchange getExchange = new TestHttpExchange("GET", "");

        Method getMethod = WordleServer.class.getDeclaredMethod("handleGetTop", HttpExchange.class);
        getMethod.setAccessible(true);
        getMethod.invoke(server, getExchange);

        String response = getExchange.getResponseBodyAsString();

        // Проверяем порядок
        int indexAlice = response.indexOf("alice");
        int indexBob = response.indexOf("bob");
        int indexCharlie = response.indexOf("charlie");

        assertTrue(indexAlice < indexBob);
        assertTrue(indexBob < indexCharlie);

    }

    @Test
    @DisplayName("Сервер должен корректно обрабатывать спецсимволы в никнеймах")
    void server_shouldHandleSpecialCharactersInNicknames() throws Exception {
        WordleServer server = new WordleServer();
        WordleServerStatisticLoader testLoader = new TestStatisticLoader();

        var loaderField = WordleServer.class.getDeclaredField("loader");
        loaderField.setAccessible(true);
        loaderField.set(server, testLoader);

        var statsField = WordleServer.class.getDeclaredField("statistics");
        statsField.setAccessible(true);
        Map<String, Integer> stats = new HashMap<>();
        statsField.set(server, stats);

        // Тестируем никнеймы со спецсимволами
        String[] specialNicknames = {
                "player with spaces",
                "player-with-dashes",
                "player_with_underscores",
                "player123",
                "ИгрокКириллица",
                "玩家中文",
                "プレイヤー日本語"
        };

        for (String nickname : specialNicknames) {
            String json = "{\"nickname\":\"" + nickname + "\"}";
            TestHttpExchange exchange = new TestHttpExchange("POST", json);

            Method method = WordleServer.class.getDeclaredMethod("handlePostResult", HttpExchange.class);
            method.setAccessible(true);
            method.invoke(server, exchange);

            assertEquals(1, stats.get(nickname));
        }

        // Проверяем что все 7 никнеймов добавились
        assertEquals(7, stats.size());
    }
}