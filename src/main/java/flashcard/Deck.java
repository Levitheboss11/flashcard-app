package flashcard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

public class Deck {
    private String deckName;
    private final List<Card> cards;

    public Deck(String deckName) {
        setDeckName(deckName);
        this.cards = new ArrayList<>();
    }

    public String getDeckName() {
        return deckName;
    }

    public void setDeckName(String deckName) {
        if (deckName == null || deckName.isBlank()) {
            throw new IllegalArgumentException("A pakli neve nem lehet üres!");
        }
        this.deckName = deckName.trim();
    }

    public void addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Nem adható hozzá null kártya!");
        }
        cards.add(card);
    }

    public void removeCard(int index) {
        if (index < 0 || index >= cards.size()) {
            throw new IndexOutOfBoundsException("Érvénytelen kártyaindex: " + index);
        }
        cards.remove(index);
    }

    public Card getCard(int index) {
        if (index < 0 || index >= cards.size()) {
            throw new IndexOutOfBoundsException("Érvénytelen kártyaindex: " + index);
        }
        return cards.get(index);
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int getCardCount() {
        return cards.size();
    }

    public Card getRandomCard() {
        if (cards.isEmpty()) {
            throw new NoSuchElementException("A pakli üres, nem választható ki véletlenszerű kártya!");
        }
        Random random = new Random();
        return cards.get(random.nextInt(cards.size()));
    }
}