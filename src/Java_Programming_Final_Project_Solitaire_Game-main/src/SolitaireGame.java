
import java.util.ArrayList;
import java.util.Collections;

public class SolitaireGame {

    private final ArrayList<Card> stock;
    private final ArrayList<Card> waste;
    private final ArrayList<FoundationPile> foundations;
    private final ArrayList<ArrayList<Card>> tableau;

    private int drawCount;
    private int movesLeft;
    private String difficulty;

    public SolitaireGame(String difficulty) {
        stock = new ArrayList<>();
        waste = new ArrayList<>();
        foundations = new ArrayList<>();
        tableau = new ArrayList<>();

        setupDifficulty(difficulty);
        initializeGame();
    }

    private void setupDifficulty(String difficulty) {
        if (difficulty == null) {
            difficulty = "medium";
        }

        this.difficulty = difficulty.trim().toLowerCase();

        switch (this.difficulty) {
            case "easy":
                drawCount = 1;
                movesLeft = 100;
                break;

            case "hard":
                drawCount = 3;
                movesLeft = 40;
                break;

            case "medium":
            default:
                this.difficulty = "medium";
                drawCount = 2;
                movesLeft = 70;
                break;
        }
    }

    private void initializeGame() {
        ArrayList<Card> deck = new ArrayList<>();

        for (Suit suit : Suit.values()) {
            foundations.add(new FoundationPile(suit));

            for (int value = 1; value <= 13; value++) {
                deck.add(new Card(suit, value));
            }
        }

        Collections.shuffle(deck);

        // Deal seven tableau columns.
        for (int column = 0; column < 7; column++) {
            ArrayList<Card> pile = new ArrayList<>();

            for (int row = 0; row <= column; row++) {
                Card card = deck.remove(0);
                card.setFaceUp(row == column);
                pile.add(card);
            }

            tableau.add(pile);
        }

        // Remaining cards go into the stock.
        for (Card card : deck) {
            card.setFaceUp(false);
            stock.add(card);
        }
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getDrawCount() {
        return drawCount;
    }

    public int getMovesLeft() {
        return movesLeft;
    }

    public int getStockSize() {
        return stock.size();
    }

    public int getWasteSize() {
        return waste.size();
    }

    public Card getWasteTop() {
        return waste.isEmpty() ? null : waste.get(waste.size() - 1);
    }

    public ArrayList<FoundationPile> getFoundations() {
        return foundations;
    }

    public ArrayList<ArrayList<Card>> getTableau() {
        return tableau;
    }

    public void drawFromStock() {
        if (stock.isEmpty()) {
            // Recycle waste back into stock.
            if (waste.isEmpty()) {
                return;
            }

            while (!waste.isEmpty()) {
                Card card = waste.remove(0);
                card.setFaceUp(false);
                stock.add(card);
            }

            return;
        }

        int amount = Math.min(drawCount, stock.size());

        for (int i = 0; i < amount; i++) {
            Card card = stock.remove(0);
            card.setFaceUp(true);
            waste.add(card);
        }
    }

    public void moveWasteToTableau(int targetColumn)
            throws InvalidMoveException {

        if (waste.isEmpty()) {
            throw new InvalidMoveException("There is no card in the waste pile.");
        }

        Card card = getWasteTop();

        if (!canPlaceOnTableau(card, targetColumn)) {
            throw new InvalidMoveException("That card cannot be placed there.");
        }

        waste.remove(waste.size() - 1);
        tableau.get(targetColumn).add(card);
        movesLeft--;
    }

    public void moveTableauToTableau(
            int sourceColumn, int cardIndex, int targetColumn)
            throws InvalidMoveException {

        if (sourceColumn == targetColumn) {
            return;
        }

        ArrayList<Card> source = tableau.get(sourceColumn);
        ArrayList<Card> target = tableau.get(targetColumn);

        if (cardIndex < 0 || cardIndex >= source.size()) {
            throw new InvalidMoveException("Invalid card selection.");
        }

        Card movingCard = source.get(cardIndex);

        if (!movingCard.isFaceUp()) {
            throw new InvalidMoveException("You cannot move a face-down card.");
        }

        if (!canPlaceOnTableau(movingCard, targetColumn)) {
            throw new InvalidMoveException("That card cannot be placed there.");
        }

        ArrayList<Card> movingCards =
                new ArrayList<>(source.subList(cardIndex, source.size()));

        source.subList(cardIndex, source.size()).clear();
        target.addAll(movingCards);

        revealTopCard(source);
        movesLeft--;
    }

    public void moveWasteToFoundation(int foundationIndex)
            throws InvalidMoveException {

        if (waste.isEmpty()) {
            throw new InvalidMoveException("There is no card in the waste pile.");
        }

        Card card = getWasteTop();
        FoundationPile foundation = foundations.get(foundationIndex);

        foundation.addCard(card);
        waste.remove(waste.size() - 1);
        movesLeft--;
    }

    public void moveTableauToFoundation(int column, int foundationIndex)
            throws InvalidMoveException {

        ArrayList<Card> pile = tableau.get(column);

        if (pile.isEmpty()) {
            throw new InvalidMoveException("That column is empty.");
        }

        Card card = pile.get(pile.size() - 1);
        FoundationPile foundation = foundations.get(foundationIndex);

        foundation.addCard(card);
        pile.remove(pile.size() - 1);

        revealTopCard(pile);
        movesLeft--;
    }

    public void moveFoundationToTableau(
            int foundationIndex, int targetColumn)
            throws InvalidMoveException {

        FoundationPile foundation = foundations.get(foundationIndex);
        Card card = foundation.getTopCard();

        if (card == null) {
            throw new InvalidMoveException("That foundation is empty.");
        }

        if (!canPlaceOnTableau(card, targetColumn)) {
            throw new InvalidMoveException("That card cannot be placed there.");
        }

        foundation.removeTopCard();
        tableau.get(targetColumn).add(card);
        movesLeft--;
    }

    private boolean canPlaceOnTableau(Card card, int targetColumn) {
        if (card == null || !card.isFaceUp()) {
            return false;
        }

        ArrayList<Card> target = tableau.get(targetColumn);

        if (target.isEmpty()) {
            return card.getValue() == 13;
        }

        Card topCard = target.get(target.size() - 1);

        boolean oppositeColors =
                !card.getSuit().getColor().equals(topCard.getSuit().getColor());

        return oppositeColors
                && card.getValue() == topCard.getValue() - 1;
    }

    private void revealTopCard(ArrayList<Card> pile) {
        if (!pile.isEmpty()) {
            pile.get(pile.size() - 1).setFaceUp(true);
        }
    }

    public boolean isWon() {
        for (FoundationPile foundation : foundations) {
            if (foundation.getCards().size() != 13) {
                return false;
            }
        }

        return true;
    }

    public boolean isGameOver() {
        return isWon() || movesLeft <= 0;
    }

    public static void main(String[] args) {
    javax.swing.SwingUtilities.invokeLater(() -> {
        GameUI ui = new GameUI();
        ui.setVisible(true);
    });
    }
}