package flashcard;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class QuizPanel extends JPanel {
    private Deck currentDeck;
    private QuizManager quizManager;
    private Card currentQuestion;

    private final JLabel statusLabel;
    private final JLabel questionLabel;
    private final JRadioButton[] optionButtons;
    private final ButtonGroup optionGroup;
    private final JLabel feedbackLabel;
    private final JButton actionButton;
    private final JButton restartButton;

    private boolean waitingForNext = false;

    public QuizPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        statusLabel = new JLabel("Válassz egy paklit a kvízhez!", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(statusLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 210), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        questionLabel = new JLabel("Kérdés helye");
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(questionLabel);
        centerPanel.add(Box.createVerticalStrut(15));

        optionGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton("Opció " + (i + 1));
            optionButtons[i].setFont(new Font("SansSerif", Font.PLAIN, 15));
            optionButtons[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            optionGroup.add(optionButtons[i]);
            centerPanel.add(optionButtons[i]);
            centerPanel.add(Box.createVerticalStrut(8));
        }

        centerPanel.add(Box.createVerticalStrut(10));
        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(feedbackLabel);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        actionButton = new JButton("Válasz ellenőrzése");
        restartButton = new JButton("Kvíz újrakezdése");

        bottomPanel.add(actionButton);
        bottomPanel.add(restartButton);
        add(bottomPanel, BorderLayout.SOUTH);

        actionButton.addActionListener(e -> handleAction());
        restartButton.addActionListener(e -> startQuiz());

        setQuizControlsEnabled(false);
    }

    public void setDeck(Deck deck) {
        this.currentDeck = deck;
        startQuiz();
    }

    public void startQuiz() {
        optionGroup.clearSelection();
        feedbackLabel.setText(" ");
        waitingForNext = false;

        if (currentDeck == null) {
            statusLabel.setText("Nincs kiválasztott pakli.");
            questionLabel.setText("Válassz ki egy paklit a fenti listából!");
            setQuizControlsEnabled(false);
            restartButton.setEnabled(false);
            return;
        }

        try {
            quizManager = new QuizManager(currentDeck);
            restartButton.setEnabled(true);
            loadNextQuestion();
        } catch (IllegalStateException ex) {
            quizManager = null;
            statusLabel.setText("Nem indítható kvíz");
            questionLabel.setText("<html><div style='width:380px;'>" + ex.getMessage() + "</div></html>");
            setQuizControlsEnabled(false);
            restartButton.setEnabled(true);
        }
    }

    private void loadNextQuestion() {
        if (quizManager == null || !quizManager.hasNextQuestion()) {
            showSummary();
            return;
        }

        currentQuestion = quizManager.getNextQuestion();
        List<String> options = quizManager.generateQuizOptions(currentQuestion);

        statusLabel.setText("Kérdés: " + (quizManager.getAnsweredCount() + 1) + " / " + quizManager.getTotalQuestions());
        questionLabel.setText("<html><div style='width:380px;'>" + escapeHtml(currentQuestion.getQuestion()) + "</div></html>");

        optionGroup.clearSelection();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(options.get(i));
            optionButtons[i].setEnabled(true);
        }

        feedbackLabel.setText(" ");
        actionButton.setText("Válasz ellenőrzése");
        actionButton.setEnabled(true);
        waitingForNext = false;
    }

    private void handleAction() {
        if (quizManager == null) return;

        if (waitingForNext) {
            loadNextQuestion();
            return;
        }

        String selectedAnswer = null;
        for (JRadioButton btn : optionButtons) {
            if (btn.isSelected()) {
                selectedAnswer = btn.getText();
                break;
            }
        }

        if (selectedAnswer == null) {
            JOptionPane.showMessageDialog(this, "Kérlek válassz egy válaszlehetőséget!", "Nincs válasz", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean correct = quizManager.checkAnswer(selectedAnswer, currentQuestion.getAnswer());
        for (JRadioButton btn : optionButtons) {
            btn.setEnabled(false);
        }

        if (correct) {
            feedbackLabel.setForeground(new Color(34, 139, 34));
            feedbackLabel.setText("Helyes válasz!");
        } else {
            feedbackLabel.setForeground(new Color(200, 30, 30));
            feedbackLabel.setText("Helytelen! A helyes válasz: " + currentQuestion.getAnswer());
        }

        waitingForNext = true;
        actionButton.setText(quizManager.hasNextQuestion() ? "Következő kérdés →" : "Eredmény megtekintése");
    }

    private void showSummary() {
        setQuizControlsEnabled(false);
        statusLabel.setText("Kvíz befejezve!");
        String summary = String.format(
                "<html>Eredmény:<br><br>Helyes válaszok: <b>%d</b><br>Helytelen válaszok: <b>%d</b><br>Százalékos arány: <b>%.1f%%</b></html>",
                quizManager.getCorrectCount(),
                quizManager.getIncorrectCount(),
                quizManager.calculateScore()
        );
        questionLabel.setText(summary);
        feedbackLabel.setText(" ");
    }

    private void setQuizControlsEnabled(boolean enabled) {
        for (JRadioButton btn : optionButtons) {
            btn.setEnabled(enabled);
            if (!enabled) btn.setText("-");
        }
        actionButton.setEnabled(enabled);
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}