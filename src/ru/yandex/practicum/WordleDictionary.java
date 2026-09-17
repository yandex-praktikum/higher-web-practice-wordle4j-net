package ru.yandex.practicum;

import java.util.*;

public class WordleDictionary {

    public static final int WORD_LENGTH = 5;

    private final List<String> words;

    public WordleDictionary(List<String> words) {
        this.words = Collections.unmodifiableList(new ArrayList<>(words));
    }

    public List<String> getWords() {
        return words;
    }

    public int size() {
        return words.size();
    }

    public boolean contains(String word) {
        return words.contains(word);
    }

    public String getRandomWord(Random random) {
        return words.get(random.nextInt(words.size()));
    }

    public static String normalize(String word) {
        return word.toLowerCase(new Locale("ru")).replace('ё', 'е');
    }

    // Классический алгоритм Wordle в два прохода корректно обрабатывает
    // повторяющиеся буквы (не выдаёт лишних "^", если буквы уже не осталось).
    public static String compareWords(String answer, String guess) {
        char[] result = new char[WORD_LENGTH];
        Map<Character, Integer> remaining = new HashMap<>();

        for (int i = 0; i < WORD_LENGTH; i++) {
            char a = answer.charAt(i);
            char g = guess.charAt(i);
            if (a == g) {
                result[i] = '+';
            } else {
                remaining.merge(a, 1, Integer::sum);
            }
        }
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (result[i] == '+') {
                continue;
            }
            char g = guess.charAt(i);
            Integer count = remaining.get(g);
            if (count != null && count > 0) {
                result[i] = '^';
                remaining.put(g, count - 1);
            } else {
                result[i] = '-';
            }
        }
        return new String(result);
    }
}