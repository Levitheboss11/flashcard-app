package flashcard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class StudyPanel extends JPanel {
    private Deck currentDeck;
    private int currentIndex = 0;
    private boolean showingAnswer = false;

    // Animációs állapotok
    private double scaleX = 1.0;        // 1.0 = teljes szélesség, 0.0 = élére fordult kártya
    private boolean isFlipping = false;
    private boolean flipSwapped = false;
    private final Timer flipTimer;

    private final JLabel progressLabel;
    private final FlipCardCanvas cardCanvas;
    private final JButton prevButton;
    private final JButton flipButton;
    private final JButton nextButton;

    public StudyPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        progressLabel = new JLabel("0 / 0", SwingConstants.CENTER);
        progressLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(progressLabel, BorderLayout.NORTH);

        cardCanvas = new FlipCardCanvas();
        cardCanvas.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cardCanvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                flipCard();
            }
        });
        add(cardCanvas, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        prevButton = new JButton("← Előző");
        flipButton = new JButton("Megfordítás");
        nextButton = new JButton("Következő →");

        controls.add(prevButton);
        controls.add(flipButton);
        controls.add(nextButton);
        add(controls, BorderLayout.SOUTH);

        prevButton.addActionListener(e -> showPrevious());
        flipButton.addActionListener(e -> flipCard());
        nextButton.addActionListener(e -> showNext());

        // ~60 FPS animációs időzítő a sima kártyafordításhoz
        flipTimer = new Timer(15, e -> animateFlipStep());

        updateView();
    }

    public void setDeck(Deck deck) {
        stopAnimation();
        this.currentDeck = deck;
        this.currentIndex = 0;
        this.showingAnswer = false;
        updateView();
    }

    public void refresh() {
        stopAnimation();
        if (currentDeck == null || currentDeck.getCardCount() == 0) {
            currentIndex = 0;
        } else if (currentIndex >= currentDeck.getCardCount()) {
            currentIndex = currentDeck.getCardCount() - 1;
        }
        showingAnswer = false;
        updateView();
    }

    private void flipCard() {
        if (currentDeck == null || currentDeck.getCardCount() == 0 || isFlipping) return;
        isFlipping = true;
        flipSwapped = false;
        flipTimer.start();
    }

    private void animateFlipStep() {
        double speed = 0.12;
        if (!flipSwapped) {
            scaleX -= speed;
            if (scaleX <= 0.0) {
                scaleX = 0.0;
                showingAnswer = !showingAnswer;
                flipSwapped = true;
            }
        } else {
            scaleX += speed;
            if (scaleX >= 1.0) {
                scaleX = 1.0;
                isFlipping = false;
                flipTimer.stop();
            }
        }
        cardCanvas.repaint();
    }

    private void stopAnimation() {
        if (flipTimer.isRunning()) {
            flipTimer.stop();
        }
        isFlipping = false;
        flipSwapped = false;
        scaleX = 1.0;
    }

    private void showPrevious() {
        if (currentDeck != null && currentIndex > 0) {
            stopAnimation();
            currentIndex--;
            showingAnswer = false;
            updateView();
        }
    }

    private void showNext() {
        if (currentDeck != null && currentIndex < currentDeck.getCardCount() - 1) {
            stopAnimation();
            currentIndex++;
            showingAnswer = false;
            updateView();
        }
    }

    private void updateView() {
        if (currentDeck == null || currentDeck.getCardCount() == 0) {
            progressLabel.setText("0 / 0");
            prevButton.setEnabled(false);
            flipButton.setEnabled(false);
            nextButton.setEnabled(false);
        } else {
            int total = currentDeck.getCardCount();
            progressLabel.setText((currentIndex + 1) + " / " + total);
            prevButton.setEnabled(currentIndex > 0);
            flipButton.setEnabled(true);
            nextButton.setEnabled(currentIndex < total - 1);
        }
        cardCanvas.repaint();
    }

    // Egyedi rajzoló panel a 3D-szerű fordításhoz, árnyékhoz és lekerekített kártyához
    private class FlipCardCanvas extends JPanel {
        public FlipCardCanvas() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int pad = 16;
            int fullW = getWidth() - pad * 2;
            int fullH = getHeight() - pad * 2;
            if (fullW <= 0 || fullH <= 0) {
                g2.dispose();
                return;
            }

            // Vízszintes összenyomás középpontból a forgás illúziójához
            int currentW = Math.max(4, (int) (fullW * scaleX));
            int x = pad + (fullW - currentW) / 2;
            int y = pad;
            int arc = 28;

            // Finom vetett árnyék
            g2.setColor(new Color(0, 0, 0, 28));
            g2.fill(new RoundRectangle2D.Double(x + 4, y + 6, currentW, fullH, arc, arc));

            // Kártya háttérszíne és kerete (Kérdés = tiszta fehér/kék, Válasz = halvány menta/zöld)
            Color bgColor = showingAnswer ? new Color(240, 252, 244) : Color.WHITE;
            Color borderColor = showingAnswer ? new Color(76, 175, 80) : new Color(100, 140, 210);

            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(x, y, currentW, fullH, arc, arc));

            g2.setStroke(new BasicStroke(2.5f));
            g2.setColor(borderColor);
            g2.draw(new RoundRectangle2D.Double(x, y, currentW, fullH, arc, arc));

            // Szövegek kirajzolása (csak ha elég széles a kártya, hogy ne torzuljon el)
            if (scaleX > 0.15) {
                Shape oldClip = g2.getClip();
                g2.setClip(new RoundRectangle2D.Double(x, y, currentW, fullH, arc, arc));

                String badgeText;
                String mainText;
                Color badgeColor;

                if (currentDeck == null || currentDeck.getCardCount() == 0) {
                    badgeText = "ÜRES";
                    mainText = currentDeck == null ? "Válassz egy paklit!" : "A pakli jelenleg üres.";
                    badgeColor = Color.GRAY;
                } else {
                    Card card = currentDeck.getCard(currentIndex);
                    if (showingAnswer) {
                        badgeText = "VÁLASZ";
                        mainText = card.getAnswer();
                        badgeColor = new Color(34, 139, 34);
                    } else {
                        badgeText = "KÉRDÉS";
                        mainText = card.getQuestion();
                        badgeColor = new Color(70, 100, 180);
                    }
                }

                // Felső címke (KÉRDÉS / VÁLASZ)
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(badgeColor);
                FontMetrics fmBadge = g2.getFontMetrics();
                int badgeX = x + (currentW - fmBadge.stringWidth(badgeText)) / 2;
                g2.drawString(badgeText, badgeX, y + 36);

                // Alsó tipp szöveg
                String hint = "Kattints a kártyára a megfordításhoz";
                g2.setFont(new Font("SansSerif", Font.ITALIC, 11));
                g2.setColor(new Color(140, 150, 165));
                FontMetrics fmHint = g2.getFontMetrics();
                int hintX = x + (currentW - fmHint.stringWidth(hint)) / 2;
                g2.drawString(hint, hintX, y + fullH - 18);

                // Fő szöveg középen (többsoros tördeléssel, ha hosszú)
                drawCenteredWrappedText(g2, mainText, x + 30, y + 60, currentW - 60, fullH - 100);

                g2.setClip(oldClip);
            }

            g2.dispose();
        }

        private void drawCenteredWrappedText(Graphics2D g2, String text, int boxX, int boxY, int boxW, int boxH) {
            if (boxW <= 20) return;
            g2.setFont(new Font("SansSerif", Font.BOLD, 24));
            g2.setColor(new Color(35, 40, 50));
            FontMetrics fm = g2.getFontMetrics();

            java.util.List<String> lines = new java.util.ArrayList<>();
            for (String paragraph : text.split("\n")) {
                StringBuilder currentLine = new StringBuilder();
                for (String word : paragraph.split(" ")) {
                    String test = currentLine.isEmpty() ? word : currentLine + " " + word;
                    if (fm.stringWidth(test) <= boxW) {
                        currentLine = new StringBuilder(test);
                    } else {
                        if (!currentLine.isEmpty()) lines.add(currentLine.toString());
                        currentLine = new StringBuilder(word);
                    }
                }
                if (!currentLine.isEmpty()) lines.add(currentLine.toString());
            }

            int lineHeight = fm.getHeight();
            int totalTextHeight = lines.size() * lineHeight;
            int startY = boxY + (boxH - totalTextHeight) / 2 + fm.getAscent();

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                int lineX = boxX + (boxW - fm.stringWidth(line)) / 2;
                g2.drawString(line, lineX, startY + i * lineHeight);
            }
        }
    }
}