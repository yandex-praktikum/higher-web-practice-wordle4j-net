package ru.yandex.practicum;

import java.util.*;

public class WordleGame {

    private static final int MAX_STEPS = 6;
    private static final int WORD_LENGTH = WordleDictionary.WORD_LENGTH;

    private final WordleDictionary dictionary;
    private final String answer;
    private int stepsLeft;
    private boolean won;
    private boolean usedHint;

    private final List<String> guesses = new ArrayList<>();
    private final List<String> hints = new ArrayList<>();
    private final Set<String> suggestedWords = new HashSet<>();

    private final Character[] correctPositions = new Character[WORD_LENGTH];
    private final Set<Character> requiredLetters = new HashSet<>();
    private final Set<Character> excludedLetters = new HashSet<>();
    private final Map<Character, Set<Integer>> wrongPositions = new HashMap<>();

    private final Random random = new Random();

    public WordleGame(WordleDictionary dictionary) {
        this.dictionary = dictionary;
        this.answer = dictionary.getRandomWord(random);
        this.stepsLeft = MAX_STEPS;
    }

    public String makeMove(String rawWord) throws InvalidWordException, WordNotFoundInDictionaryException {
        String word = WordleDictionary.normalize(rawWord.trim());

        if (word.length() != WORD_LENGTH || !word.matches("[а-я]{5}")) {
            throw new InvalidWordException("Слово должно состоять ровно из 5 русских букв");
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionaryException("Слова \"" + word + "\" нет в словаре");
        }

        stepsLeft--;
        String hint = WordleDictionary.compareWords(answer, word);
        guesses.add(word);
        hints.add(hint);
        updateConstraints(word, hint);

        if (word.equals(answer)) {
            won = true;
        }
        return hint;
    }

    public String suggestWord() {
        usedHint = true;
        List<String> candidates = new ArrayList<>();
        for (String word : dictionary.getWords()) {
            if (guesses.contains(word) || suggestedWords.contains(word)) {
                continue;
            }
            if (matchesConstraints(word)) {
                candidates.add(word);
            }
        }
        if (candidates.isEmpty()) {
            throw new GameStateException("Подходящих слов не найдено — подсказка потеряла решение");
        }
        String suggestion = candidates.get(random.nextInt(candidates.size()));
        suggestedWords.add(suggestion);
        return suggestion;
    }

    private boolean matchesConstraints(String word) {
        for (int i = 0; i < WORD_LENGTH; i++) {
            char c = word.charAt(i);
            if (correctPositions[i] != null && correctPositions[i] != c) {
                return false;
            }
            Set<Integer> banned = wrongPositions.get(c);
            if (banned != null && banned.contains(i)) {
                return false;
            }
        }
        for (char required : requiredLetters) {
            if (word.indexOf(required) < 0) {
                return false;
            }
        }
        for (char excluded : excludedLetters) {
            if (word.indexOf(excluded) >= 0) {
                return false;
            }
        }
        return true;
    }

    // Два прохода: сначала фиксируем "+" и "^" (буква точно есть),
    // и только потом помечаем буквы как исключённые, иначе слово с
    // повторяющейся буквой ("-" на одной позиции, "+" на другой) будет
    // ошибочно вычеркнуто из словаря подсказок.
    private void updateConstraints(String guess, String hint) {
        for (int i = 0; i < WORD_LENGTH; i++) {
            char c = guess.charAt(i);
            char h = hint.charAt(i);
            if (h == '+') {
                correctPositions[i] = c;
                requiredLetters.add(c);
            } else if (h == '^') {
                requiredLetters.add(c);
                wrongPositions.computeIfAbsent(c, k -> new HashSet<>()).add(i);
            }
        }
        for (int i = 0; i < WORD_LENGTH; i++) {
            char c = guess.charAt(i);
            char h = hint.charAt(i);
            if (h == '-' && !requiredLetters.contains(c)) {
                excludedLetters.add(c);
            }
        }
    }

    public boolean isFinished() {
        return won || stepsLeft <= 0;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isUsedHint() {
        return usedHint;
    }

    public int getStepsLeft() {
        return stepsLeft;
    }

    public String getAnswer() {
        return answer;
    }

    public List<String> getGuesses() {
        return Collections.unmodifiableList(guesses);
    }

    public List<String> getHints() {
        return Collections.unmodifiableList(hints);
    }
}