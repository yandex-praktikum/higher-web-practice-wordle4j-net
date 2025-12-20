package ru.yandex.practicum.core;

import ru.yandex.practicum.exceptions.WordNotFoundException;
import ru.yandex.practicum.repository.WordleDictionary;

import java.io.PrintWriter;
import java.util.*;

public class WordleGame {
    private final WordleDictionary dictionary;
    private final PrintWriter logWriter;
    private String hiddenWord;
    private int attemptsLeft;
    private boolean isGameWon;
    private List<String> candidateWords;
    private final Random random;

    private static final int MAX_ATTEMPTS = 6;

    public WordleGame(WordleDictionary dictionary, PrintWriter logWriter) {
        this.dictionary = dictionary;
        this.logWriter = logWriter;
        this.random = new Random();
    }

    public void startNewGame() {
        this.hiddenWord = dictionary.getRandomWord();
        this.attemptsLeft = MAX_ATTEMPTS;
        this.isGameWon = false;
        this.candidateWords = dictionary.getFullList();
        logWriter.println("Новая игра началась. Загадано слово: " + hiddenWord);
        logWriter.flush();
    }

    public String guessLetter(String userGuess) {
        String guess = userGuess.toLowerCase().replace('ё', 'е');

        if (guess.length() != 5) {
            throw new IllegalArgumentException("Слово должно состоять из 5 букв.");
        }
        if (!dictionary.contains(guess)) {
            throw new WordNotFoundException("Слова '" + guess + "' нет в словаре.");
        }
        attemptsLeft--;
        String resultMask = generateMask(hiddenWord, guess);
        logWriter.println("Игрок ввел: " + guess + " → маска: " + resultMask);
        if (resultMask.equals("+++++")) {
            isGameWon = true;
            logWriter.println("Игрок угадал слово: " + hiddenWord);
        } else if (attemptsLeft == 0) {
            logWriter.println("Игрок проиграл. Загаданное слово: " + hiddenWord);
        }

        updateCandidates(guess, resultMask);

        return resultMask;
    }

    public String getHint() {
        if (candidateWords.isEmpty()) {
            return "Нет подходящих слов";
        }
        return candidateWords.get(random.nextInt(candidateWords.size()));
    }

    public boolean isGameEnded() {
        return isGameWon || attemptsLeft == 0;
    }

    public boolean isWin() {
        return isGameWon;
    }

    public int getAttemptsLeft() {
        return attemptsLeft;
    }

    public String getHiddenWord() {
        return hiddenWord;
    }

    private String generateMask(String target, String guess) {
        StringBuilder mask = new StringBuilder("-----");
        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == target.charAt(i)) {
                mask.setCharAt(i, '+');
            }
        }
        Map<Character, Integer> count = new HashMap<>();
        for (char c : target.toCharArray()) {
            count.merge(c, 1, Integer::sum);
        }
        for (int i = 0; i < 5; i++) {
            char c = guess.charAt(i);
            if (mask.charAt(i) == '+' || count.getOrDefault(c, 0) == 0) {
                continue;
            }
            if (guess.charAt(i) != target.charAt(i)) {
                mask.setCharAt(i, '^');
                count.merge(c, -1, Integer::sum);
            }
        }
        return mask.toString();
    }

    private void updateCandidates(String guess, String mask) {
        Iterator<String> iterator = candidateWords.iterator();
        while (iterator.hasNext()) {
            String candidate = iterator.next();
            String candidateMask = generateMask(candidate, guess);
            if (!candidateMask.equals(mask)) {
                iterator.remove();
            }
        }
    }
}