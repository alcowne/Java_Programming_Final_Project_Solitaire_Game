import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class CardPanel extends JPanel {
    private static final int CARD_WIDTH = 88;
    private static final int CARD_HEIGHT = 124;

    private Card card;
    private boolean faceDown;
    private String emptyText;
    private int clickableHeight = CARD_HEIGHT;

    public CardPanel(Card card, boolean faceDown, String emptyText) {
        this.card = card;
        this.faceDown = faceDown;
        this.emptyText = emptyText;
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setMinimumSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setOpaque(false);
    }

    public void setCard(Card card, boolean faceDown, String emptyText) {
        this.card = card;
        this.faceDown = faceDown;
        this.emptyText = emptyText;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int x = 3;
        int y = 3;
        int w = getWidth() - 7;
        int h = getHeight() - 7;

        if (faceDown) {
            drawCardBack(g, x, y, w, h);
        } else if (card != null) {
            drawFaceUpCard(g, x, y, w, h);
        } else {
            drawEmptySlot(g, x, y, w, h);
        }

        g.dispose();
    }

    private void drawCardBack(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 12, 12);

        g.setColor(new Color(35, 75, 145));
        g.fillRoundRect(x + 4, y + 4, w - 8, h - 8, 9, 9);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(x + 9, y + 9, w - 18, h - 18, 7, 7);

        for (int i = 17; i < h - 12; i += 12) {
            g.drawLine(x + 10, y + i, x + w - 10, y + i - 10);
        }
    }

    private void drawFaceUpCard(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 45));
        g.fillRoundRect(x + 2, y + 3, w, h, 12, 12);

        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 12, 12);

        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(x, y, w, h, 12, 12);

        Color suitColor = card.getSuit().getColor().equals("Red")
                ? new Color(190, 25, 35)
                : new Color(25, 25, 30);

        String rank = card.getValueName();
        String symbol = card.getSuit().getSymbol();

        g.setColor(suitColor);

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(rank, x + 8, y + 23);

        g.setFont(new Font("SansSerif", Font.PLAIN, 17));
        g.drawString(symbol, x + 8, y + 42);

        g.setFont(new Font("SansSerif", Font.PLAIN, 43));
        int symbolWidth = g.getFontMetrics().stringWidth(symbol);

        g.drawString(symbol, x + (w - symbolWidth) / 2, y + 79);

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        int rankWidth = g.getFontMetrics().stringWidth(rank);

        g.drawString(rank, x + w - rankWidth - 8, y + h - 9);
    }

    private void drawEmptySlot(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(255, 255, 255, 24));
        g.fillRoundRect(x, y, w, h, 12, 12);

        g.setColor(new Color(220, 240, 225, 150));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, y, w, h, 12, 12);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));

        String text = emptyText == null ? "" : emptyText;
        int textWidth = g.getFontMetrics().stringWidth(text);

        g.drawString(text, x + (w - textWidth) / 2, y + h / 2 + 5);
    }

    public void setClickableHeight(int height) {
    clickableHeight = Math.max(1, Math.min(height, CARD_HEIGHT));
    }

    @Override
    public boolean contains(int x, int y) {
        return x >= 0
                && x < getWidth()
                && y >= 0
                && y < clickableHeight;
    }

    public Card getCard() {
    return card;
    }
}