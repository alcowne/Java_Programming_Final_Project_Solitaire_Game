import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class GameUI extends JFrame {

    private static final int CARD_WIDTH = 88;
    private static final int CARD_HEIGHT = 124;
    private static final int COLUMN_GAP = 140;
    private static final int TABLEAU_Y = 205;

    private SolitaireGame game;
    private JPanel board;
    private JLabel statusLabel;
    private JLabel stockLabel;
    private JComboBox<String> difficultyChoice;

    private enum SourceType {
        WASTE, TABLEAU, FOUNDATION
    }

    private SourceType dragSource;
    private int sourceColumn;
    private int sourceIndex;
    private int sourceFoundation;

    private Point dragStart;
    private final List<CardPanel> draggedPanels = new ArrayList<>();
    private final List<Point> originalPositions = new ArrayList<>();

    public GameUI() {
        super("Klondike Solitaire");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 850);
        setMinimumSize(new Dimension(1000, 750));
        setLocationRelativeTo(null);

        game = new SolitaireGame("medium");

        buildInterface();
        refreshBoard();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(31, 112, 72));
        setContentPane(root);

        JPanel controls = new JPanel(new FlowLayout());
        controls.setBackground(new Color(25, 90, 58));

        JLabel title = new JLabel("SOLITAIRE");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        controls.add(title);

        controls.add(new JLabel("Difficulty:"));

        difficultyChoice = new JComboBox<>(
                new String[]{"Easy", "Medium", "Hard"});
        difficultyChoice.setSelectedItem("Medium");
        controls.add(difficultyChoice);
        difficultyChoice.addActionListener(e -> startNewGame());

        JButton newGameButton = new JButton("New Game");
        controls.add(newGameButton);

        statusLabel = new JLabel("Drag cards to move them.");
        statusLabel.setForeground(Color.WHITE);
        controls.add(statusLabel);

        root.add(controls, BorderLayout.NORTH);

        board = new JPanel(null);
        board.setPreferredSize(new Dimension(1080, 780));
        board.setBackground(new Color(31, 112, 72));

        root.add(new JScrollPane(board), BorderLayout.CENTER);

        newGameButton.addActionListener(e -> startNewGame());
    }

    private void startNewGame() {
        String difficulty =
                (String) difficultyChoice.getSelectedItem();

        game = new SolitaireGame(difficulty);
        statusLabel.setText("New " + difficulty + " game started.");
        refreshBoard();
    }

    private JLabel makeLabel(String text, int x, int y, int width) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setBounds(x, y, width, 22);
        board.add(label);
        return label;
    }

    private CardPanel createCardPanel(Card card, boolean faceDown,
                                      String emptyText, int x, int y) {
        CardPanel panel = new CardPanel(card, faceDown, emptyText);

        panel.setBounds(x, y, CARD_WIDTH, CARD_HEIGHT);
        board.add(panel);
        board.setComponentZOrder(panel, 0);


        return panel;
    }

    private void refreshBoard() {
        board.removeAll();

        makeLabel("STOCK", 20, 5, CARD_WIDTH);
        makeLabel("WASTE", 125, 5, CARD_WIDTH);
        makeLabel("FOUNDATIONS", 480, 5, 450);
        makeLabel("TABLEAU", 20, 175, 980);

        // Stock pile.
        CardPanel stockPanel = createCardPanel(
                null, game.getStockSize() > 0, "Recycle",
                20, 30);

        stockLabel = new JLabel(
                "Cards: " + game.getStockSize()
                + " | Draw: " + game.getDrawCount());

        stockLabel.setForeground(Color.WHITE);
        stockLabel.setBounds(10, 155, 115, 20);
        board.add(stockLabel);

        stockPanel.setToolTipText("Click to draw cards");

        stockPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                game.drawFromStock();
                statusLabel.setText(
                        "Drew " + game.getDrawCount() + " card(s), if available.");
                refreshBoard();
            }
        });

        // Waste pile.
        Card wasteTop = game.getWasteTop();

        CardPanel wastePanel = createCardPanel(
                wasteTop, false, "Empty",
                125, 30);

        if (wasteTop != null) {
            addDragListener(wastePanel, SourceType.WASTE, -1, -1, 0);
        }

        // Four foundations.
        for (int i = 0; i < 4; i++) {
            FoundationPile foundation = game.getFoundations().get(i);
            Card top = foundation.getTopCard();

            int x = 480 + i * 110;

            CardPanel panel = createCardPanel(
                    top, false, foundation.getTargetSuit().getSymbol(),
                    x, 30);

            if (top != null) {
                addDragListener(
                        panel, SourceType.FOUNDATION, -1, -1, i);
            }
        }

        // Seven tableau columns.
        ArrayList<ArrayList<Card>> columns = game.getTableau();

        for (int column = 0; column < 7; column++) {
            ArrayList<Card> pile = columns.get(column);
            int x = 20 + column * COLUMN_GAP;

            if (pile.isEmpty()) {
                CardPanel emptyPanel = createCardPanel(
                        null, false, "K", x, TABLEAU_Y);

                addEmptyColumnListener(emptyPanel, column);
            } else {
                int y = TABLEAU_Y;


                for (int index = 0; index < pile.size(); index++) {
                    Card card = pile.get(index);

                    CardPanel panel = createCardPanel(
                            card, !card.isFaceUp(), "",
                            x, y);

                    int verticalOffset = card.isFaceUp() ? 32 : 25;

                    // Only the visible section of covered cards receives clicks.
                    if (index < pile.size() - 1) {
                        panel.setClickableHeight(verticalOffset);
                    } else {
                        // The last card can be clicked anywhere.
                        panel.setClickableHeight(CARD_HEIGHT);
                    }

                    if (card.isFaceUp()) {
                        addDragListener(
                                panel, SourceType.TABLEAU,
                                column, index, -1);
                    }

                    y += verticalOffset;
                }
            }
        }

        board.revalidate();
        board.repaint();

        if (game.isWon()) {
            JOptionPane.showMessageDialog(
                    this, "Congratulations! You won!");
        }
    }

    private void addEmptyColumnListener(
            CardPanel panel, int column) {

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                // Empty columns are handled by dropping a dragged King.
            }
        });
    }

    private void addDragListener(
            CardPanel panel,
            SourceType type,
            int column,
            int index,
            int foundation) {

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                beginDrag(panel, type, column, index, foundation, e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                finishDrag(e);
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                moveDraggedCards(e);
            }
        });
    }

    private void beginDrag(
            CardPanel panel,
            SourceType type,
            int column,
            int index,
            int foundation,
            MouseEvent e) {
        dragSource = type;
        sourceColumn = column;
        sourceIndex = index;
        sourceFoundation = foundation;

        draggedPanels.clear();
        originalPositions.clear();

        dragStart = SwingUtilities.convertPoint(
                panel, e.getPoint(), board);

        if (type == SourceType.TABLEAU) {
            ArrayList<Card> pile = game.getTableau().get(column);

            for (int i = index; i < pile.size(); i++) {
                CardPanel cardPanel = findPanelForCard(pile.get(i));

                if (cardPanel != null) {
                    draggedPanels.add(cardPanel);
                    originalPositions.add(cardPanel.getLocation());
                }
            }
        } else {
            draggedPanels.add(panel);
            originalPositions.add(panel.getLocation());
        }
    }

    private CardPanel findPanelForCard(Card card) {
    for (Component component : board.getComponents()) {
        if (component instanceof CardPanel panel) {
            if (panel.getCard() == card) {
                return panel;
            }
        }
    }

    return null;
    }



    private void moveDraggedCards(MouseEvent e) {
        if (dragStart == null || draggedPanels.isEmpty()) {
            return;
        }

        Point current = SwingUtilities.convertPoint(
                (Component) e.getSource(), e.getPoint(), board);

        int dx = current.x - dragStart.x;
        int dy = current.y - dragStart.y;

        for (int i = 0; i < draggedPanels.size(); i++) {
            Point original = originalPositions.get(i);

            draggedPanels.get(i).setLocation(
                    original.x + dx, original.y + dy);
        }
    }

    private void finishDrag(MouseEvent e) {
        if (dragStart == null || draggedPanels.isEmpty()) {
            return;
        }

        Point drop = SwingUtilities.convertPoint(
                (Component) e.getSource(), e.getPoint(), board);

        try {
            if (drop.y < 170 && drop.x >= 480 && drop.x < 920) {
                int foundation = (drop.x - 480) / 110;
                moveToFoundation(foundation);
            } else {
                int column = getColumnAt(drop.x);

                if (column >= 0) {
                    moveToTableau(column);
                }
            }
        } catch (InvalidMoveException ex) {
            statusLabel.setText(ex.getMessage());
        }

        dragStart = null;
        draggedPanels.clear();
        originalPositions.clear();

        refreshBoard();
    }

    private int getColumnAt(int x) {
        for (int column = 0; column < 7; column++) {
            int columnX = 20 + column * COLUMN_GAP;

            if (x >= columnX - 10 && x <= columnX + CARD_WIDTH + 10) {
                return column;
            }
        }

        return -1;
    }

    private void moveToTableau(int targetColumn)
            throws InvalidMoveException {

        switch (dragSource) {
            case WASTE:
                game.moveWasteToTableau(targetColumn);
                break;

            case TABLEAU:
                game.moveTableauToTableau(
                        sourceColumn, sourceIndex, targetColumn);
                break;

            case FOUNDATION:
                game.moveFoundationToTableau(
                        sourceFoundation, targetColumn);
                break;
        }

        statusLabel.setText("Card moved.");
    }

    private void moveToFoundation(int foundation)
            throws InvalidMoveException {

        if (foundation < 0 || foundation >= 4) {
            return;
        }

        switch (dragSource) {
            case WASTE:
                game.moveWasteToFoundation(foundation);
                break;

            case TABLEAU:
                // Only the top card of a tableau pile can go to a foundation.
                if (sourceIndex != game.getTableau()
                        .get(sourceColumn).size() - 1) {
                    throw new InvalidMoveException(
                            "Only the top card can move to a foundation.");
                }

                game.moveTableauToFoundation(
                        sourceColumn, foundation);
                break;

            case FOUNDATION:
                throw new InvalidMoveException(
                        "Move foundation cards to a tableau column.");
        }

        statusLabel.setText("Card moved to foundation.");
    }

   
}