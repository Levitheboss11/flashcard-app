package flashcard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class DeckStorageTest {

    private final DeckStorage storage = new DeckStorage();

    @Test
    void testSaveAndLoadFromFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("decks.json");

        Deck deck = new Deck("Angol szavak");
        deck.addCard(new Card("apple", "alma"));
        deck.addCard(new Card("book", "könyv"));

        Map<String, Deck> decksToSave = new LinkedHashMap<>();
        decksToSave.put(deck.getDeckName(), deck);

        storage.saveToFile(decksToSave, file);
        assertTrue(Files.exists(file));

        Map<String, Deck> loadedDecks = storage.loadFromFile(file);
        assertEquals(1, loadedDecks.size());
        assertTrue(loadedDecks.containsKey("Angol szavak"));
        assertEquals(2, loadedDecks.get("Angol szavak").getCardCount());
        assertEquals(new Card("apple", "alma"), loadedDecks.get("Angol szavak").getCard(0));
    }

    @Test
    void testLoadMissingFileThrowsIOException(@TempDir Path tempDir) {
        Path missingFile = tempDir.resolve("nem_letezik.json");
        assertThrows(IOException.class, () -> storage.loadFromFile(missingFile));
    }

    @Test
    void testLoadInvalidJsonThrowsIOException(@TempDir Path tempDir) throws IOException {
        Path corruptedFile = tempDir.resolve("hibas.json");
        Files.writeString(corruptedFile, "{ ez nem ervenyes json [");

        assertThrows(IOException.class, () -> storage.loadFromFile(corruptedFile));
    }
}