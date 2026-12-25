package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Автор: D.Belousov (Ckomopox80).
 * Состояние одной партии Wordle: ответ, попытки, подсказки и результат.
 */
public class WordleGame {

    public static final int MAX_ATTEMPTS = 6;
    private final WordleDictionary dictionary;
    private final PrintWriter log;
    private final Random random;
    private final String answer;
    private final List<String> attempts = new ArrayList<>();
    private final List<String> feedbacks = new ArrayList<>();
    private int steps = MAX_ATTEMPTS;
    private boolean won;
    private boolean hintUsed;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this(dictionary, log, new Random());
    }

    WordleGame(WordleDictionary dictionary, PrintWriter log, Random random) {
        this(dictionary, Objects.requireNonNull(dictionary, "dictionary").getRandomWord(random), log, random);
    }

    WordleGame(WordleDictionary dictionary, String answer, PrintWriter log, Random random) {
        this.dictionary = Objects.requireNonNull(dictionary, "dictionary");
        this.log = Objects.requireNonNull(log, "log");
        this.random = Objects.requireNonNull(random, "random");
        String normalizedAnswer = WordleDictionary.normalize(answer);
        if (!WordleDictionary.isValidWord(normalizedAnswer) || !dictionary.contains(normalizedAnswer)) {
            throw new IllegalArgumentException("Загаданное слово должно быть пятибуквенным словом из словаря");
        }
        this.answer = normalizedAnswer;
    }

    /**
     * Проверяет обычную попытку игрока. Некорректный ввод не расходует попытку.
     */
    public String submitGuess(String rawInput) throws InvalidWordException, WordNotFoundInDictionary {
        ensureGameIsActive();
        String normalized = WordleDictionary.normalize(rawInput);
        if (normalized.isEmpty()) {
            throw new InvalidWordException("Введите слово из пяти русских букв или нажмите Enter для подсказки");
        }
        if (!WordleDictionary.isValidWord(normalized)) {
            throw new InvalidWordException("Слово должно состоять из пяти русских букв");
        }
        if (!dictionary.contains(normalized)) {
            throw new WordNotFoundInDictionary("Слова «" + normalized + "» нет в словаре");
        }
        return applyGuess(normalized, false);
    }

    /**
     * Ход компьютера по пустому вводу: выбирает согласованное слово и сразу проверяет его.
     */
    public String submitHintGuess() {
        ensureGameIsActive();
        List<String> possibleWords = findPossibleWords();
        if (possibleWords.isEmpty()) {
            log.println("Невозможное состояние игры: не осталось слов для подсказки");
            throw new IllegalStateException("Не удалось подобрать подходящее слово для подсказки");
        }
        String hint = possibleWords.get(random.nextInt(possibleWords.size()));
        return applyGuess(hint, true);
    }

    private String applyGuess(String word, boolean hint) {
        String feedback = WordleDictionary.calculateFeedback(word, answer);
        attempts.add(word);
        feedbacks.add(feedback);
        steps--;
        won = word.equals(answer);
        if (hint) {
            hintUsed = true;
        }
        log.println((hint ? "Подсказка: " : "Ход: ") + word + " -> " + feedback
                + ", осталось попыток: " + steps);
        return feedback;
    }

    /**
     * Возвращает слова из словаря, которые согласуются со всей историей партии
     * и ещё не использовались как попытки.
     */
    List<String> findPossibleWords() {
        List<String> possibleWords = new ArrayList<>();
        for (String word : dictionary.getWords()) {
            if (attempts.contains(word)) {
                continue;
            }
            boolean consistent = true;
            for (int i = 0; i < attempts.size(); i++) {
                String expectedFeedback = WordleDictionary.calculateFeedback(attempts.get(i), word);
                if (!expectedFeedback.equals(feedbacks.get(i))) {
                    consistent = false;
                    break;
                }
            }
            if (consistent) {
                possibleWords.add(word);
            }
        }
        return possibleWords;
    }

    private void ensureGameIsActive() {
        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена");
        }
    }

    public boolean isFinished() {
        return won || steps == 0;
    }

    public boolean isWon() {
        return won;
    }

    public int getStepsRemaining() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }

    public List<String> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }

    public List<String> getFeedbacks() {
        return Collections.unmodifiableList(feedbacks);
    }

    public String getLastAttempt() {
        return attempts.isEmpty() ? null : attempts.get(attempts.size() - 1);
    }

    public String getLastFeedback() {
        return feedbacks.isEmpty() ? null : feedbacks.get(feedbacks.size() - 1);
    }

    public boolean hasUsedHint() {
        return hintUsed;
    }
}
