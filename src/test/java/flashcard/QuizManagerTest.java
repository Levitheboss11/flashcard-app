package flashcard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class QuizManagerTest {

    private Deck deck;
    private QuizManager quizManager;

    @BeforeEach
    void setUp() {
        deck = new Deck("Teszt pakli");
        deck.addCard(new Card("Q1", "A1"));
        deck.addCard(new Card("Q2", "A2"));
        deck.addCard(new Card("Q3", "A3"));
        deck.addCard(new Card("Q4", "A4"));
        quizManager = new QuizManager(deck);
    }

    @Test
    void testInsufficientCardsThrowsException() {
        Deck smallDeck = new Deck("Kicsi pakli");
        smallDeck.addCard(new Card("Q1", "A1"));
        smallDeck.addCard(new Card("Q2", "A2"));

        assertThrows(IllegalStateException.class, () -> new QuizManager(smallDeck));
    }

    @Test
    void testGenerateQuizOptions() {
        Card target = deck.getCard(0);
        List<String> options = quizManager.generateQuizOptions(target);

        assertEquals(4, options.size());
        assertTrue(options.contains("A1"));
        assertEquals(4, new HashSet<>(options).size()); // Nincs duplikáció
    }

    @Test
    void testCheckAnswerAndCalculateScore() {
        assertEquals(0.0, quizManager.calculateScore(), 0.001); // Nulla kérdéses eset

        assertTrue(quizManager.checkAnswer("A1", "A1"));
        assertFalse(quizManager.checkAnswer("A2", "A1"));
        assertTrue(quizManager.checkAnswer("A3", "A3"));
        assertFalse(quizManager.checkAnswer(null, "A4"));

        assertEquals(2, quizManager.getCorrectCount());
        assertEquals(2, quizManager.getIncorrectCount());
        assertEquals(50.0, quizManager.calculateScore(), 0.001);
    }
}