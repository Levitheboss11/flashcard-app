package flashcard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    private Deck deck;

    @BeforeEach
    void setUp() {
        deck = new Deck("Angol szavak");
    }

    @Test
    void testAddCardAndGetCardCount() {
        assertEquals(0, deck.getCardCount());

        deck.addCard(new Card("apple", "alma"));
        deck.addCard(new Card("book", "könyv"));

        assertEquals(2, deck.getCardCount());
        assertThrows(IllegalArgumentException.class, () -> deck.addCard(null));
    }

    @Test
    void testRemoveCard() {
        Card c1 = new Card("apple", "alma");
        Card c2 = new Card("book", "könyv");
        deck.addCard(c1);
        deck.addCard(c2);

        deck.removeCard(0);
        assertEquals(1, deck.getCardCount());
        assertEquals(c2, deck.getCard(0));

        assertThrows(IndexOutOfBoundsException.class, () -> deck.removeCard(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> deck.removeCard(5));
    }

    @Test
    void testGetRandomCard() {
        assertThrows(NoSuchElementException.class, () -> deck.getRandomCard());

        Card c1 = new Card("apple", "alma");
        Card c2 = new Card("book", "könyv");
        deck.addCard(c1);
        deck.addCard(c2);

        Card randomCard = deck.getRandomCard();
        assertTrue(randomCard.equals(c1) || randomCard.equals(c2));
    }
}