package flashcard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EditorPanel extends JPanel {
    private Deck currentDeck;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable cardTable;
    private final JButton addButton;
    private final JButton editButton;
    private final JButton deleteButton;

    public EditorPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new String[]{"Kérdés / Kifejezés", "Válasz / Jelentés"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cardTable = new JTable(tableModel);
        cardTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cardTable.setRowHeight(24);
        add(new JScrollPane(cardTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addButton = new JButton("Új kártya");
        editButton = new JButton("Módosítás");
        deleteButton = new JButton("Törlés");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addCard());
        editButton.addActionListener(e -> editCard());
        deleteButton.addActionListener(e -> deleteCard());

        refreshTable();
    }

    public void setDeck(Deck deck) {
        this.currentDeck = deck;
        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        boolean hasDeck = currentDeck != null;
        addButton.setEnabled(hasDeck);
        editButton.setEnabled(hasDeck);
        deleteButton.setEnabled(hasDeck);

        if (hasDeck) {
            for (Card card : currentDeck.getCards()) {
                tableModel.addRow(new Object[]{card.getQuestion(), card.getAnswer()});
            }
        }
    }

    private void addCard() {
        if (currentDeck == null) return;

        JTextField questionField = new JTextField(20);
        JTextField answerField = new JTextField(20);
        JPanel form = createCardForm(questionField, answerField);

        int res = JOptionPane.showConfirmDialog(this, form, "Új kártya hozzáadása", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Card card = new Card(questionField.getText(), answerField.getText());
                currentDeck.addCard(card);
                refreshTable();
                onDataChanged.run();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Hibás adat", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editCard() {
        if (currentDeck == null) return;
        int selectedRow = cardTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Válassz ki egy kártyát a táblázatból!", "Nincs kiválasztva", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Card existing = currentDeck.getCard(selectedRow);
        JTextField questionField = new JTextField(existing.getQuestion(), 20);
        JTextField answerField = new JTextField(existing.getAnswer(), 20);
        JPanel form = createCardForm(questionField, answerField);

        int res = JOptionPane.showConfirmDialog(this, form, "Kártya módosítása", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                String oldQuestion = existing.getQuestion();
                existing.setQuestion(questionField.getText());
                try {
                    existing.setAnswer(answerField.getText());
                } catch (IllegalArgumentException ex) {
                    existing.setQuestion(oldQuestion);
                    throw ex;
                }
                refreshTable();
                onDataChanged.run();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Hibás adat", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteCard() {
        if (currentDeck == null) return;
        int selectedRow = cardTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Válassz ki egy kártyát a törléshez!", "Nincs kiválasztva", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Biztosan törlöd a kiválasztott kártyát?", "Megerősítés", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            currentDeck.removeCard(selectedRow);
            refreshTable();
            onDataChanged.run();
        }
    }

    private JPanel createCardForm(JTextField questionField, JTextField answerField) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("Kérdés / Kifejezés:"));
        panel.add(questionField);
        panel.add(new JLabel("Válasz / Jelentés:"));
        panel.add(answerField);
        return panel;
    }
}