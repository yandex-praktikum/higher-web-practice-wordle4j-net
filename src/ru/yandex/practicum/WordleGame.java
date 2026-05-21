package ru.yandex.practicum;

import ru.yandex.practicum.exception.GameStateException;
import ru.yandex.practicum.exception.InvalidAlphabetException;
import ru.yandex.practicum.exception.InvalidWordLengthException;
import ru.yandex.practicum.exception.WordNotFoundInDictionaryException;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/*
 * Состояние игры: ходы, подсказки, оставшиеся попытки. Без работы с консолью.
 */
public class WordleGame {

    private final WordleDictionary dictionary;
    private final PrintWriter log;
    private final String answer;
    private final Set<String> candidates;
    private final List<String> guesses;
    private final List<String> guessHints;
    private final List<String> suggestedHints;
    private int steps;
    private boolean won;
    private boolean finished;
    private boolean hintsUsed;

    public WordleGame(WordleDictionary dictionary, PrintWriter log)
            throws GameStateException {
        this.dictionary = dictionary;
        this.log = log;
        this.answer = dictionary.getRandomWord();
        this.candidates = dictionary.getAllWordsSet();
        this.steps = WordleConstants.MAX_STEPS;
        this.guesses = new ArrayList<>();
        this.guessHints = new ArrayList<>();
        this.suggestedHints = new ArrayList<>();
        this.won = false;
        this.finished = false;
        this.hintsUsed = false;
        log.println("Начата игра. Осталось попыток: " + steps + ", кандидатов: " + candidates.size());
        if (!candidates.contains(answer)) {
            throw new GameStateException("Загаданное слово отсутствует среди кандидатов");
        }
    }

    public WordleGame(WordleDictionary dictionary, PrintWriter log, String answer) {
        this.dictionary = dictionary;
        this.log = log;
        this.answer = WordleDictionary.normalize(answer);
        this.candidates = dictionary.getAllWordsSet();
        this.steps = WordleConstants.MAX_STEPS;
        this.guesses = new ArrayList<>();
        this.guessHints = new ArrayList<>();
        this.suggestedHints = new ArrayList<>();
        this.won = false;
        this.finished = false;
        this.hintsUsed = false;
    }

    public int getStepsLeft() {
        return steps;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isHintsUsed() {
        return hintsUsed;
    }

    public int getStepsUsed() {
        return WordleConstants.MAX_STEPS - steps;
    }

    public int getCandidatesCount() {
        return candidates.size();
    }

    public List<String> getGuesses() {
        return Collections.unmodifiableList(guesses);
    }

    public List<String> getGuessHints() {
        return Collections.unmodifiableList(guessHints);
    }

    public String getAnswer() {
        return answer;
    }

    public void validateInput(String rawInput)
            throws InvalidWordLengthException, InvalidAlphabetException, WordNotFoundInDictionaryException {
        if (rawInput == null || rawInput.isBlank()) {
            return;
        }

        String word = WordleDictionary.normalize(rawInput);
        if (word.length() != WordleConstants.WORD_LENGTH) {
            throw new InvalidWordLengthException(
                    "Слово должно состоять из " + WordleConstants.WORD_LENGTH + " букв");
        }
        if (!WordleDictionary.isValidRussianWord(word)) {
            throw new InvalidAlphabetException("Слово должно состоять только из русских букв");
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionaryException("Слова нет в словаре");
        }
    }

    public String makeHint() throws GameStateException {
        ensureGameInProgress();
        List<String> excluded = new ArrayList<>(guesses);
        excluded.addAll(suggestedHints);

        String hint = dictionary.pickHintWord(candidates, excluded, guesses, answer);
        if (hint == null) {
            throw new GameStateException(
                    "Новых подсказок нет: все подходящие слова уже показаны. Попробуйте ввести слово.");
        }

        suggestedHints.add(hint);
        hintsUsed = true;
        log.println("Выдана подсказка: " + hint + ", кандидатов: " + candidates.size());
        return hint;
    }

    public String makeMove(String rawInput)
            throws InvalidWordLengthException, InvalidAlphabetException,
            WordNotFoundInDictionaryException, GameStateException {
        ensureGameInProgress();

        if (rawInput == null || rawInput.isBlank()) {
            return makeHint();
        }

        validateInput(rawInput);
        String word = WordleDictionary.normalize(rawInput);

        if (guesses.contains(word)) {
            throw new GameStateException("Это слово уже вводилось");
        }

        String hint = WordleDictionary.analyzeGuess(word, answer);
        guesses.add(word);
        guessHints.add(hint);
        WordleDictionary.retainMatchingCandidates(candidates, word, hint);
        steps--;

        log.println("Ход: " + word + " -> " + hint + ", осталось попыток: " + steps
                + ", кандидатов: " + candidates.size());

        if (!candidates.contains(answer)) {
            throw new GameStateException("Внутренняя ошибка: загаданное слово исключено из кандидатов");
        }

        if (word.equals(answer)) {
            won = true;
            finished = true;
        } else if (steps == 0) {
            finished = true;
        }

        return hint;
    }

    private void ensureGameInProgress() {
        if (finished) {
            throw new GameStateException("Игра уже завершена");
        }
    }
}
