package flashcard;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DeckStorage {
    private final Gson gson;

    public DeckStorage() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void saveToFile(Map<String, Deck> decks, Path filePath) throws IOException {
        if (decks == null) {
            throw new IllegalArgumentException("A paklik listája nem lehet null!");
        }
        if (filePath == null) {
            throw new IllegalArgumentException("A fájl elérési útja nem lehet null!");
        }

        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        List<Deck> deckList = new ArrayList<>(decks.values());
        try (Writer writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            gson.toJson(deckList, writer);
        }
    }

    public Map<String, Deck> loadFromFile(Path filePath) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("A fájl elérési útja nem lehet null!");
        }
        if (!Files.exists(filePath)) {
            throw new IOException("A fájl nem található: " + filePath);
        }

        Type listType = new TypeToken<List<Deck>>() {}.getType();
        List<Deck> loadedDecks;

        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            loadedDecks = gson.fromJson(reader, listType);
        } catch (JsonSyntaxException e) {
            throw new IOException("Hibás JSON formátum a fájlban!", e);
        }

        Map<String, Deck> result = new LinkedHashMap<>();
        if (loadedDecks == null) {
            return result;
        }

        for (Deck rawDeck : loadedDecks) {
            if (rawDeck == null || rawDeck.getDeckName() == null || rawDeck.getDeckName().isBlank()) {
                throw new IOException("Érvénytelen pakli adat a fájlban!");
            }
            Deck validDeck = new Deck(rawDeck.getDeckName());
            if (rawDeck.getCards() != null) {
                for (Card rawCard : rawDeck.getCards()) {
                    if (rawCard == null || rawCard.getQuestion() == null || rawCard.getAnswer() == null) {
                        throw new IOException("Érvénytelen kártya adat a pakliban: " + validDeck.getDeckName());
                    }
                    validDeck.addCard(new Card(rawCard.getQuestion(), rawCard.getAnswer()));
                }
            }
            result.put(validDeck.getDeckName(), validDeck);
        }

        return result;
    }
}