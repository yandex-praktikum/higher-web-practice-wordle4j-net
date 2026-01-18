package ru.yandex.practicum;

import ru.yandex.practicum.exception.NotCorrectLengthException;
import ru.yandex.practicum.exception.UnlimitedException;
import ru.yandex.practicum.exception.WordNotFoundException;

import java.io.PrintWriter;
import java.util.ArrayList;

/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {
    public static final int LENGTH_WORD = 5;
    public static final int MAX_STEPS = 6;
    private final PrintWriter log;
    private String answer;
    private int steps;
    private final WordleDictionary dictionary;

    private final WordleDictionary userAttempts;

    private final WordleDictionary helps;

    private boolean isHelp;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this.dictionary = dictionary;
        this.log = log;
        this.userAttempts = new WordleDictionary(new ArrayList<>(), log);
        this.answer = dictionary.getRandomWord();
        this.helps = new WordleDictionary(dictionary.getWords(), log);
    }

    public String getAnswer() {
        return answer;
    }

    public boolean checkAttempt(String attempt) {
        return answer.equalsIgnoreCase(normalizeWord(attempt));
    }

    public String getClue(String attempt) {
        attempt = normalizeWord(attempt);
        log.println("Получение подсказки для попытки: " + attempt + " и ответа: " + answer);
        StringBuilder clue = new StringBuilder(LENGTH_WORD);
        for (int i = 0; i < LENGTH_WORD; i++) {
            char character = attempt.charAt(i);
            if (character == answer.charAt(i)) {
                clue.append("+");
            } else if (answer.contains(String.valueOf(character))) {
                clue.append("^");
            } else {
                clue.append("-");
            }
        }
        log.println("Подсказка: " + clue);
        return clue.toString();
    }

    public String getHelp() {
        isHelp = true;
        if (userAttempts.isEmpty()) {
            log.println("Получение первой помощи");
            return dictionary.getRandomWord();
        } else {
            String clue = getClue(userAttempts.getLastWord());
            log.println("Получение помощи");
            return dictionary.getWordByClue(clue, userAttempts.getLastWord(), userAttempts, helps);
        }
    }

    public void addAttempt(String attempt) {
        if (attempt.length() != LENGTH_WORD) {
            log.println("У попытки [" + attempt + "] должна быть корректная длина " + LENGTH_WORD);
            throw new NotCorrectLengthException("Должна быть корректная длина " + LENGTH_WORD);
        }
        if (!dictionary.contains(attempt)) {
            log.println("Попытка [" + attempt + "] должна содержаться в словаре");
            throw new WordNotFoundException();
        }
        if (steps == MAX_STEPS - 1) {
            log.println("Превышен лимит попыток");
            throw new UnlimitedException();
        }
        this.userAttempts.addWord(attempt);
        this.steps++;
    }

    private String normalizeWord(String word) {
        return word.toLowerCase().replaceAll("ё", "е");
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public int getSteps() {
        return steps;
    }

    public boolean isHelp() {
        return isHelp;
    }
}
