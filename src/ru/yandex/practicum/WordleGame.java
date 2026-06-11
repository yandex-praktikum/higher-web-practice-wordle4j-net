package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.WordleGameException;
import ru.yandex.practicum.exceptions.WordleNotGameException;
import java.io.PrintWriter;
import java.util.LinkedHashSet;
import java.util.HashSet;
import java.util.Set;

public class WordleGame {

    private final String answer;
    private int steps = 6;
    private final WordleDictionary dictionary;
    private final PrintWriter logWriter;
    private final Set<String> userAttempts = new LinkedHashSet<>();
    private final Set<Character> wrongLetters = new HashSet<>();
    private final Set<Character> misplacedLetters = new HashSet<>();
    private final char[] correctPositions = new char[5];

    public WordleGame(WordleDictionary dictionary, PrintWriter logWriter) {
        if (dictionary == null || dictionary.getWords().isEmpty()) {
            throw new RuntimeException("Словарь не может быть пустымю");
        }
        this.dictionary = dictionary;
        this.logWriter = logWriter;
        this.answer = dictionary.getRandomWord().toLowerCase();

        if (this.answer == null || this.answer.length() != 5) {
            throw new WordleNotGameException("Неправильное загаданное слово");
        }

        this.logWriter.println("Игра началась. Загаданное слово: " + this.answer);
    }

    public String guess(String word) throws WordleGameException {
        if (steps <= 0) {
            throw new WordleNotGameException("Закончились попытки");
        }

        String guessWord = word.toLowerCase().trim().replace("ё", "е");

        if (!guessWord.matches("^[а-я]+$")) {
            throw new WordleGameException("Слово должно состоять только из русских букв");
        }

        if (guessWord.length() != 5) {
            throw new WordleGameException("Слово должно состоять ровно из 5 букв.");
        }

        if (!dictionary.hasWord(guessWord)) {
            throw new WordleGameException("Такого слова нет в словаре.");
        }

        userAttempts.add(guessWord);
        steps--;

        logWriter.println("Шаги " + steps + ", Слово, введенное пользователем: " + guessWord);

        if (guessWord.equals(answer)) {
            return "+++++";
        }

        char[] secretChars = answer.toCharArray();
        char[] guessChars = guessWord.toCharArray();
        boolean[] secretUsed = new boolean[5];
        boolean[] guessUsed = new boolean[5];
        char[] checkResult = {'-', '-', '-', '-', '-'};

        for (int i = 0; i < 5; i++) {
            if (guessChars[i] == secretChars[i]) {
                checkResult[i] = '+';
                secretUsed[i] = true;
                guessUsed[i] = true;

                correctPositions[i] = guessChars[i];
            }
        }

        for (int i = 0; i < 5; i++) {
            if (guessUsed[i]) continue;

            boolean found = false;
            for (int j = 0; j < 5; j++) {
                if (!secretUsed[j] && guessChars[i] == secretChars[j]) {
                    checkResult[i] = '^';
                    secretUsed[j] = true;
                    found = true;

                    misplacedLetters.add(guessChars[i]);
                    break;
                }
            }
            if (!found) {
                char wrongChar = guessChars[i];
                if (!answer.contains(String.valueOf(wrongChar))) {
                    wrongLetters.add(wrongChar);
                }
            }
        }

        StringBuilder stringBuilder = new StringBuilder();
        for (char ch : checkResult) {
            stringBuilder.append(ch);
        }

        String finalCheck = stringBuilder.toString();
        logWriter.println("Результат проверки слова: " + finalCheck);
        return finalCheck;
    }

    public String getHelp() {

        if (userAttempts.isEmpty()) {
            return dictionary.getRandomWord();
        }

        for (String word : dictionary.getWords()) {

            if (userAttempts.contains(word)) {
                continue;
            }

            boolean isSuitable = true;

            for (int i = 0; i < 5; i++) {
                if (wrongLetters.contains(word.charAt(i))) {
                    isSuitable = false;
                    break;
                }
            }
            if (!isSuitable) continue;

            for (char letters : misplacedLetters) {
                boolean alreadyCorrect = false;
                for (char c : correctPositions) {
                    if (c == letters) {
                        alreadyCorrect = true;
                        break;
                    }
                }
                if (alreadyCorrect) continue;

                if (word.indexOf(letters) == -1) {
                    isSuitable = false;
                    break;
                }
            }

            if (!isSuitable) continue;

            for (int i = 0; i < 5; i++) {
                if (correctPositions[i] != '\u0000' && word.charAt(i) != correctPositions[i]) {
                    isSuitable = false;
                    break;
                }
            }

            if (isSuitable) {
                logWriter.println("Подсказка: " + word);
                return word;
            }
        }
        return dictionary.getRandomWord();
    }

    public int getSteps() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }
}
