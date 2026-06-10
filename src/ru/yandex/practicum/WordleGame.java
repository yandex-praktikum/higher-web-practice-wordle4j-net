package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class WordleGame {
    public static final int MAX_STEPS = 6;

    private final String answer;
    private final WordleDictionary dictionary;
    private final PrintWriter log;
    private final List<GuessResult> guesses = new ArrayList<GuessResult>();
    private final Set<String> usedHints = new HashSet<String>();

    private int remainingSteps;
    private boolean won;
    private boolean hintsUsed;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this(dictionary, dictionary.randomWord(), log);
    }

    public WordleGame(WordleDictionary dictionary, String answer, PrintWriter log) {
        this.dictionary = dictionary;
        this.answer = WordleDictionary.normalize(answer);
        this.log = log;
        this.remainingSteps = MAX_STEPS;
        if (!dictionary.contains(this.answer)) {
            throw new WordleGameException("Ответ отсутствует в словаре.");
        }
        log.println("Answer selected, length=" + this.answer.length());
        log.flush();
    }

    public GuessResult guess(String rawGuess) throws WordleGameException {
        if (isFinished()) {
            throw new WordleGameException("Игра уже завершена.");
        }
        String guess = validateGuess(rawGuess);
        String pattern = buildHintPattern(guess, answer);
        remainingSteps--;
        won = guess.equals(answer);
        GuessResult result = new GuessResult(guess, pattern);
        guesses.add(result);
        log.println("Guess=" + guess + ", pattern=" + pattern + ", remainingSteps=" + remainingSteps);
        log.flush();
        return result;
    }

    public String suggest() {
        hintsUsed = true;
        List<String> candidates = findCandidates();
        for (String candidate : candidates) {
            if (!usedHints.contains(candidate) && !containsGuess(candidate)) {
                usedHints.add(candidate);
                log.println("Hint=" + candidate);
                log.flush();
                return candidate;
            }
        }
        throw new WordleGameException("Не удалось найти подходящую подсказку.");
    }

    public List<String> findCandidates() {
        List<String> candidates = new ArrayList<String>();
        for (String word : dictionary.getWords()) {
            if (matchesHistory(word)) {
                candidates.add(word);
            }
        }
        return candidates;
    }

    public static String buildHintPattern(String guess, String answer) {
        char[] result = new char[guess.length()];
        boolean[] answerUsed = new boolean[answer.length()];

        for (int i = 0; i < guess.length(); i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                result[i] = '!';
                answerUsed[i] = true;
            } else {
                result[i] = '.';
            }
        }

        for (int i = 0; i < guess.length(); i++) {
            if (result[i] == '!') {
                continue;
            }
            for (int j = 0; j < answer.length(); j++) {
                if (!answerUsed[j] && guess.charAt(i) == answer.charAt(j)) {
                    result[i] = '?';
                    answerUsed[j] = true;
                    break;
                }
            }
        }
        return new String(result);
    }

    private String validateGuess(String rawGuess) {
        String guess = WordleDictionary.normalize(rawGuess);
        if (guess.isEmpty()) {
            throw new InvalidWordException("Введите слово или пустую строку для подсказки.");
        }
        if (guess.length() != answer.length()) {
            throw new InvalidWordException("Слово должно содержать " + answer.length() + " букв.");
        }
        if (!WordleDictionary.isRussianWord(guess)) {
            throw new InvalidWordException("Используйте только русские буквы.");
        }
        if (!dictionary.contains(guess)) {
            throw new WordNotFoundInDictionaryException("Такого слова нет в словаре.");
        }
        return guess;
    }

    private boolean matchesHistory(String candidate) {
        for (GuessResult guess : guesses) {
            if (!buildHintPattern(guess.getWord(), candidate).equals(guess.getPattern())) {
                return false;
            }
        }
        return true;
    }

    private boolean containsGuess(String word) {
        for (GuessResult guess : guesses) {
            if (guess.getWord().equals(word)) {
                return true;
            }
        }
        return false;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isFinished() {
        return won || remainingSteps <= 0;
    }

    public int getRemainingSteps() {
        return remainingSteps;
    }

    public int getUsedSteps() {
        return MAX_STEPS - remainingSteps;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isHintsUsed() {
        return hintsUsed;
    }

    public List<GuessResult> getGuesses() {
        return new ArrayList<GuessResult>(guesses);
    }

    public Set<Character> getKnownLetters() {
        Set<Character> letters = new LinkedHashSet<Character>();
        for (GuessResult guess : guesses) {
            for (int i = 0; i < guess.getPattern().length(); i++) {
                if (guess.getPattern().charAt(i) != '.') {
                    letters.add(guess.getWord().charAt(i));
                }
            }
        }
        return letters;
    }
}
