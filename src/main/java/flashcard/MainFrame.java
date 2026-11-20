package flashcard;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private static final Path DEFAULT_FILE = Paths.get("decks.json");

    private final Map<String, Deck> decks = new LinkedHashMap<>();
    private final DeckStorage storage = new DeckStorage();

    private final JComboBox<String> deckComboBox;
    private final JButton renameDeckButton;
    private final JButton deleteDeckButton;

    private final EditorPanel editorPanel;
    private final StudyPanel studyPanel;
    private final QuizPanel quizPanel;
    private final JTabbedPane tabbedPane;

    private boolean isUpdatingCombo = false;

    public MainFrame() {
        super("Tanulókártya (Flashcard) Alkalmazás");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);

        setJMenuBar(createMenuBar());

        // Felső paklikezelő sáv
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        topBar.add(new JLabel("Aktuális pakli:"));
        deckComboBox = new JComboBox<>();
        deckComboBox.setPreferredSize(new Dimension(220, 26));
        topBar.add(deckComboBox);

        JButton newDeckButton = new JButton("Új pakli");
        renameDeckButton = new JButton("Átnevezés");
        deleteDeckButton = new JButton("Törlés");

        topBar.add(newDeckButton);
        topBar.add(renameDeckButton);
        topBar.add(deleteDeckButton);

        add(topBar, BorderLayout.NORTH);

        // Középső nézetek (JTabbedPane)
        editorPanel = new EditorPanel(this::onCardsModified);
        studyPanel = new StudyPanel();
        quizPanel = new QuizPanel();

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Pakli szerkesztő", editorPanel);
        tabbedPane.addTab("Tanuló mód", studyPanel);
        tabbedPane.addTab("Kvíz mód", quizPanel);

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 1) {
                studyPanel.refresh();
            } else if (idx == 2) {
                quizPanel.startQuiz();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        // Eseménykezelők
        deckComboBox.addActionListener(e -> {
            if (!isUpdatingCombo) {
                onDeckSelected();
            }
        });
        newDeckButton.addActionListener(e -> createNewDeck());
        renameDeckButton.addActionListener(e -> renameCurrentDeck());
        deleteDeckButton.addActionListener(e -> deleteCurrentDeck());

        loadDefaultDataOnStartup();
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Fájl");

        JMenuItem saveItem = new JMenuItem("Mentés");
        JMenuItem saveAsItem = new JMenuItem("Mentés másként...");
        JMenuItem loadItem = new JMenuItem("Betöltés...");
        JMenuItem exitItem = new JMenuItem("Kilépés");

        saveItem.addActionListener(e -> saveToFile(DEFAULT_FILE));
        saveAsItem.addActionListener(e -> chooseAndSave());
        loadItem.addActionListener(e -> chooseAndLoad());
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    private void loadDefaultDataOnStartup() {
        if (Files.exists(DEFAULT_FILE)) {
            try {
                Map<String, Deck> loaded = storage.loadFromFile(DEFAULT_FILE);
                decks.clear();
                decks.putAll(loaded);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Hiba az alapértelmezett fájl betöltésekor:\n" + ex.getMessage(),
                        "Betöltési hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
        refreshDeckComboBox(null);
    }

    private void refreshDeckComboBox(String selectDeckName) {
        isUpdatingCombo = true;
        deckComboBox.removeAllItems();
        for (String name : decks.keySet()) {
            deckComboBox.addItem(name);
        }
        if (selectDeckName != null && decks.containsKey(selectDeckName)) {
            deckComboBox.setSelectedItem(selectDeckName);
        } else if (deckComboBox.getItemCount() > 0) {
            deckComboBox.setSelectedIndex(0);
        }
        isUpdatingCombo = false;
        onDeckSelected();
    }

    private Deck getSelectedDeck() {
        String name = (String) deckComboBox.getSelectedItem();
        return name != null ? decks.get(name) : null;
    }

    private void onDeckSelected() {
        Deck selected = getSelectedDeck();
        boolean hasDeck = selected != null;
        renameDeckButton.setEnabled(hasDeck);
        deleteDeckButton.setEnabled(hasDeck);

        editorPanel.setDeck(selected);
        studyPanel.setDeck(selected);
        quizPanel.setDeck(selected);
    }

    private void onCardsModified() {
        studyPanel.refresh();
    }

    private void createNewDeck() {
        String input = JOptionPane.showInputDialog(this, "Add meg az új pakli nevét:", "Új pakli", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;

        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A pakli neve nem lehet üres!", "Hibás név", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (decks.containsKey(trimmed)) {
            JOptionPane.showMessageDialog(this, "Már létezik ilyen nevű pakli!", "Duplikált név", JOptionPane.ERROR_MESSAGE);
            return;
        }

        decks.put(trimmed, new Deck(trimmed));
        refreshDeckComboBox(trimmed);
    }

    private void renameCurrentDeck() {
        Deck current = getSelectedDeck();
        if (current == null) return;

        String oldName = current.getDeckName();
        String input = (String) JOptionPane.showInputDialog(this, "Add meg a pakli új nevét:", "Pakli átnevezése",
                JOptionPane.PLAIN_MESSAGE, null, null, oldName);
        if (input == null) return;

        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A pakli neve nem lehet üres!", "Hibás név", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!trimmed.equals(oldName) && decks.containsKey(trimmed)) {
            JOptionPane.showMessageDialog(this, "Már létezik ilyen nevű pakli!", "Duplikált név", JOptionPane.ERROR_MESSAGE);
            return;
        }

        decks.remove(oldName);
        current.setDeckName(trimmed);
        decks.put(trimmed, current);
        refreshDeckComboBox(trimmed);
    }

    private void deleteCurrentDeck() {
        Deck current = getSelectedDeck();
        if (current == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Biztosan törlöd a(z) \"" + current.getDeckName() + "\" paklit és az összes kártyáját?",
                "Pakli törlése", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            decks.remove(current.getDeckName());
            refreshDeckComboBox(null);
        }
    }

    private void saveToFile(Path path) {
        try {
            storage.saveToFile(decks, path);
            JOptionPane.showMessageDialog(this, "Sikeres mentés ide:\n" + path.toAbsolutePath(),
                    "Mentés", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Hiba mentés közben:\n" + ex.getMessage(),
                    "Mentési hiba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chooseAndSave() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("decks.json"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            saveToFile(chooser.getSelectedFile().toPath());
        }
    }

    private void chooseAndLoad() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Map<String, Deck> loaded = storage.loadFromFile(chooser.getSelectedFile().toPath());
                decks.clear();
                decks.putAll(loaded);
                refreshDeckComboBox(null);
                JOptionPane.showMessageDialog(this, "Paklik sikeresen betöltve!", "Betöltés", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Hiba betöltés közben:\n" + ex.getMessage(),
                        "Betöltési hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}