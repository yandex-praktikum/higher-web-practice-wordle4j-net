package ru.yandex.practicum.game;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import ru.yandex.practicum.exceptions.EmptyHintDictionaryException;
import ru.yandex.practicum.exceptions.WordLengthException;
import ru.yandex.practicum.exceptions.WordNotFoundException;
import ru.yandex.practicum.server.PlayerStatistics;

import java.util.*;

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
@Slf4j
public class WordleGame {
    private static final Integer MAX_STEPS = 6;
    private static final Character GUESSED_LETTER = '+';
    private static final Character MISSED_LETTER = '-';
    private static final Character OTHER_POSITION_LETTER = '^';

    @Getter
    private final String answer;
    @Getter
    private int steps;
    private int hintsCount = 0;
    private final WordleDictionary dictionary;
    private List<String> candidates;
    @Getter
    private boolean success = false;

    public WordleGame(WordleDictionary dictionary) {
        this.dictionary = dictionary;
        this.candidates = new ArrayList<>(dictionary.getWords());
        this.answer = dictionary.getRandomWord();
        this.steps = MAX_STEPS;
    }

    public boolean isOver() {
        return success || steps == 0;
    }

    public String checkWord(String word) throws WordNotFoundException, WordLengthException {
        log.info("Проверка слова \"{}\"", word);
        word = WordleDictionaryLoader.normalize(word);
        if (word.length() != WordleDictionaryLoader.WORD_LENGTH) {
            log.error("Слово должно состоять из {} букв", + WordleDictionaryLoader.WORD_LENGTH);
            throw new WordLengthException("Слово должно состоять из " + WordleDictionaryLoader.WORD_LENGTH + " букв");
        }
        if (!dictionary.contains(word)) {
            log.error("Слово {} отсутствует в словаре", word);
            throw new WordNotFoundException("Слово " + word + " отсутствует в словаре");
        }
        --steps;
        if (word.equals(answer)) {
            log.info("Пользователь отгадал слово!");
            success = true;
            return answer;
        }
        String wordMask = getWordMask(word, answer);
        updateCandidates(word, wordMask);
        return wordMask;
    }

    public String getHint() throws EmptyHintDictionaryException {
        if (candidates.isEmpty()) {
            log.error("Подсказки отсутствуют");
            throw new EmptyHintDictionaryException("Подсказки отсутствуют");
        }
        String word = candidates.getFirst();
        log.info("Запрошена подсказка. Подсказано слово \"{}\"", word);
        ++hintsCount;
        return word;
    }

    public PlayerStatistics getStatistics() {
        return new PlayerStatistics(MAX_STEPS - steps, hintsCount);
    }

    private String getWordMask(String word, String target) {
        log.trace("Вычисление маски слова \"{}\"", word);
        char[] wordMask = new char[word.length()];
        Map<Character, Integer> targetLetters = getWordLettersFreq(target);
        // Простановка отгаданных букв
        for (int i = 0; i < word.length(); ++i) {
            if (target.charAt(i) == word.charAt(i)) {
                targetLetters.computeIfPresent(target.charAt(i), (k, v) -> --v);
                wordMask[i] = GUESSED_LETTER;
            }
        }
        // Остальная часть маски
        for (int i = 0; i < word.length(); ++i) {
            Character ch = word.charAt(i);
            if (target.charAt(i) == word.charAt(i)) continue;
            if (targetLetters.getOrDefault(ch, 0) > 0) {
                targetLetters.computeIfPresent(ch, (k, v) -> --v);
                wordMask[i] = OTHER_POSITION_LETTER;
            } else {
                wordMask[i] = MISSED_LETTER;
            }
        }
        return new String(wordMask);
    }

    private void updateCandidates(String word, String mask) {
        List<String> newCandidates = new ArrayList<>();
        for (String candidate : candidates) {
            if (getWordMask(word, candidate).equals(mask)) {
                newCandidates.add(candidate);
            }
        }
        candidates = newCandidates;
        log.info("Количество подходящих слов: {}", candidates.size());
    }

    private Map<Character, Integer> getWordLettersFreq(String word) {
        Map<Character, Integer> wordLetters = new HashMap<>();
        for (int i = 0; i < word.length(); ++i) {
            wordLetters.compute(word.charAt(i), (k, v) -> v == null ? 1 : ++v);
        }
        return wordLetters;
    }
}
