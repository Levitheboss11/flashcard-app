package flashcard;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Test
    void testGetQuestionAndAnswer() {
        Card card = new Card("  apple  ", "  alma  ");
        assertEquals("apple", card.getQuestion());
        assertEquals("alma", card.getAnswer());
    }

    @Test
    void testSetQuestionAndAnswerValid() {
        Card card = new Card("dog", "kutya");
        card.setQuestion("cat");
        card.setAnswer("macska");

        assertEquals("cat", card.getQuestion());
        assertEquals("macska", card.getAnswer());
    }

    @Test
    void testSetQuestionAndAnswerInvalid() {
        Card card = new Card("dog", "kutya");

        assertThrows(IllegalArgumentException.class, () -> new Card("", "alma"));
        assertThrows(IllegalArgumentException.class, () -> new Card("apple", "   "));
        assertThrows(IllegalArgumentException.class, () -> new Card(null, "alma"));
        assertThrows(IllegalArgumentException.class, () -> card.setQuestion(""));
        assertThrows(IllegalArgumentException.class, () -> card.setAnswer(null));
    }

    @Test
    void testEqualsAndHashCode() {
        Card card1 = new Card("book", "könyv");
        Card card2 = new Card("book", "könyv");
        Card card3 = new Card("pen", "toll");

        assertEquals(card1, card2);
        assertEquals(card1.hashCode(), card2.hashCode());
        assertNotEquals(card1, card3);
        assertNotEquals(card1, null);
    }
}