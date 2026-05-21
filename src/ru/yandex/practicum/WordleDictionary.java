package ru.yandex.practicum;

import ru.yandex.practicum.exception.DictionaryEmptyException;
import ru.yandex.practicum.exception.GameStateException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/*
 * Словарь игры: хранит слова, нормализацию, сравнение букв и подбор подсказок.
 */
public class WordleDictionary {

    private final List<String> words;
    private final Set<String> wordSet;
    private final Random random;

    public WordleDictionary(List<String> words) throws DictionaryEmptyException {
        if (words == null || words.isEmpty()) {
            throw new DictionaryEmptyException("Словарь не содержит подходящих слов для игры");
        }
        this.words = List.copyOf(words);
        this.wordSet = new HashSet<>(this.words);
        this.random = new Random();
    }

    public List<String> getWords() {
        return words;
    }

    public Set<String> getAllWordsSet() {
        return new HashSet<>(wordSet);
    }

    public int size() {
        return words.size();
    }

    public boolean isEmpty() {
        return words.isEmpty();
    }

    public boolean contains(String word) {
        return wordSet.contains(normalize(word));
    }

    public String getRandomWord() throws GameStateException {
        if (words.isEmpty()) {
            throw new GameStateException("Словарь пуст, невозможно начать игру");
        }
        return words.get(random.nextInt(words.size()));
    }

    public static String normalize(String word) {
        if (word == null) {
            return "";
        }
        return word.trim().toLowerCase().replace('ё', 'е');
    }

    public static boolean isValidRussianWord(String word) {
        if (word == null || word.isBlank()) {
            return false;
        }
        String normalized = normalize(word);
        if (normalized.length() != WordleConstants.WORD_LENGTH) {
            return false;
        }
        for (int i = 0; i < normalized.length(); i++) {
            char ch = normalized.charAt(i);
            if (ch < 'а' || ch > 'я') {
                return false;
            }
        }
        return true;
    }

    public static String analyzeGuess(String guess, String answer) {
        String normalizedGuess = normalize(guess);
        String normalizedAnswer = normalize(answer);
        if (normalizedGuess.length() != WordleConstants.WORD_LENGTH
                || normalizedAnswer.length() != WordleConstants.WORD_LENGTH) {
            throw new IllegalArgumentException("Слова должны состоять из 5 букв");
        }

        StringBuilder result = new StringBuilder(WordleConstants.WORD_LENGTH);
        boolean[] answerUsed = new boolean[WordleConstants.WORD_LENGTH];
        boolean[] guessUsed = new boolean[WordleConstants.WORD_LENGTH];

        for (int i = 0; i < WordleConstants.WORD_LENGTH; i++) {
            result.append(WordleConstants.HINT_ABSENT);
        }

        for (int i = 0; i < WordleConstants.WORD_LENGTH; i++) {
            if (normalizedGuess.charAt(i) == normalizedAnswer.charAt(i)) {
                result.setCharAt(i, WordleConstants.HINT_EXACT);
                answerUsed[i] = true;
                guessUsed[i] = true;
            }
        }

        for (int i = 0; i < WordleConstants.WORD_LENGTH; i++) {
            if (guessUsed[i]) {
                continue;
            }
            char guessChar = normalizedGuess.charAt(i);
            for (int j = 0; j < WordleConstants.WORD_LENGTH; j++) {
                if (!answerUsed[j] && normalizedAnswer.charAt(j) == guessChar) {
                    result.setCharAt(i, WordleConstants.HINT_PRESENT);
                    answerUsed[j] = true;
                    break;
                }
            }
        }

        return result.toString();
    }

    public static boolean matchesHint(String guess, String candidate, String expectedHint) {
        return analyzeGuess(guess, candidate).equals(expectedHint);
    }

    public static void retainMatchingCandidates(Set<String> candidates, String guess, String hint) {
        candidates.removeIf(candidate -> !matchesHint(guess, candidate, hint));
    }

    public List<String> filterCandidates(List<String> guesses, List<String> hints) {
        if (guesses.size() != hints.size()) {
            throw new IllegalArgumentException("Количество догадок и подсказок должно совпадать");
        }

        Set<String> candidates = getAllWordsSet();
        for (int i = 0; i < guesses.size(); i++) {
            retainMatchingCandidates(candidates, guesses.get(i), hints.get(i));
        }
        return new ArrayList<>(candidates);
    }

    public String pickHintWord(Set<String> candidates, List<String> excludedWords,
                               List<String> guessedWords, String secretAnswer) {
        List<String> available = buildAvailableHints(candidates, excludedWords, secretAnswer);
        if (available.isEmpty()) {
            available = buildAvailableHints(candidates, guessedWords, secretAnswer);
        }
        if (available.isEmpty()) {
            return null;
        }
        return available.get(random.nextInt(available.size()));
    }

    private List<String> buildAvailableHints(Set<String> candidates, List<String> excludedWords,
                                             String secretAnswer) {
        List<String> available = new ArrayList<>();
        String normalizedAnswer = normalize(secretAnswer);
        for (String candidate : candidates) {
            if (candidate.equals(normalizedAnswer)) {
                continue;
            }
            if (!excludedWords.contains(candidate)) {
                available.add(candidate);
            }
        }
        return available;
    }
}
