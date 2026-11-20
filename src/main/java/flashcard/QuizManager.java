package flashcard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class QuizManager {
    private final Deck deck;
    private final List<Card> shuffledCards;
    private int currentIndex;
    private int correctCount;
    private int answeredCount;

    public QuizManager(Deck deck) {
        if (deck == null) {
            throw new IllegalArgumentException("A pakli nem lehet null!");
        }
        long distinctAnswers = deck.getCards().stream()
                .map(Card::getAnswer)
                .distinct()
                .count();
        if (distinctAnswers < 4) {
            throw new IllegalStateException("Legalább 4 különböző válaszú kártya szükséges a kvíz indításához!");
        }

        this.deck = deck;
        this.shuffledCards = new ArrayList<>(deck.getCards());
        Collections.shuffle(this.shuffledCards);
        this.currentIndex = 0;
        this.correctCount = 0;
        this.answeredCount = 0;
    }

    public boolean hasNextQuestion() {
        return currentIndex < shuffledCards.size();
    }

    public Card getNextQuestion() {
        if (!hasNextQuestion()) {
            throw new IllegalStateException("Nincs több kérdés a kvízben!");
        }
        return shuffledCards.get(currentIndex++);
    }

    public List<String> generateQuizOptions(Card correctCard) {
        if (correctCard == null) {
            throw new IllegalArgumentException("A helyes kártya nem lehet null!");
        }

        Set<String> optionsSet = new HashSet<>();
        optionsSet.add(correctCard.getAnswer());

        List<Card> pool = new ArrayList<>(deck.getCards());
        Collections.shuffle(pool);

        for (Card candidate : pool) {
            if (optionsSet.size() == 4) {
                break;
            }
            optionsSet.add(candidate.getAnswer());
        }

        if (optionsSet.size() < 4) {
            throw new IllegalStateException("Nem sikerült 4 különböző válaszlehetőséget generálni!");
        }

        List<String> options = new ArrayList<>(optionsSet);
        Collections.shuffle(options);
        return options;
    }

    public boolean checkAnswer(String selected, String correct) {
        answeredCount++;
        boolean isCorrect = selected != null && selected.equals(correct);
        if (isCorrect) {
            correctCount++;
        }
        return isCorrect;
    }

    public double calculateScore() {
        if (answeredCount == 0) {
            return 0.0;
        }
        return (correctCount * 100.0) / answeredCount;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getIncorrectCount() {
        return answeredCount - correctCount;
    }

    public int getTotalQuestions() {
        return shuffledCards.size();
    }

    public int getAnsweredCount() {
        return answeredCount;
    }
}