package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.List;
import java.util.Random;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {
    private final PrintWriter log;
    private List<String> words;

    public WordleDictionary(List<String> words, PrintWriter log) {
        this.words = words;
        this.log = log;
    }

    public boolean addWord(String word) {
        return words.add(word);
    }

    public boolean contains(String word) {
        return words.contains(word);
    }

    public boolean isEmpty() {
        return words.isEmpty();
    }

    public String getLastWord() {
        return words.getLast();
    }

    public String getRandomWord() {
        Random random = new Random();
        if (words.size() == 0)
            return null;
        String word = words.get(random.nextInt(words.size()) - 1);
        log.println("Запрос на получение случайного слова: " + word);
        return word;
    }

    public String getWordByClue(String clue, String attempt, WordleDictionary userAttempts, WordleDictionary wordsByClue) {
        log.println("Получение помощи");
        wordsByClue.getWords().removeIf(word -> userAttempts.contains(word) || !isCorrectWord(clue, attempt, word));
        log.println("Подошло " + wordsByClue.getWords().size() + " слов");
        return wordsByClue.getFirst();
    }

    private String getFirst() {
        return words.getFirst();
    }

    public boolean isCorrectWord(String clue, String attempt, String word) {
        log.println("Проверка на соответствие слова: [" + word + "] с подсказкой [" + clue + "] и попыткой [" + attempt + "]");
        for (int i = 0; i < attempt.length(); i++) {
            char clueByIndex = clue.charAt(i);
            char letterByIndex = attempt.charAt(i);
            if (clueByIndex == '-' && word.contains(String.valueOf(letterByIndex))) {
                return false;
            } else if (clueByIndex == '^' && (!word.contains(String.valueOf(letterByIndex)) || letterByIndex == word.charAt(i))) {
                return false;
            } else if (clueByIndex == '+' && letterByIndex != word.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    public List<String> getWords() {
        return words;
    }
}
