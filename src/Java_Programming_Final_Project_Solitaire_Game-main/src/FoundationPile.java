import java.util.ArrayList;

public class FoundationPile implements CardPile {
    private final Suit targetSuit;
    private final ArrayList<Card> cards;

    public FoundationPile(Suit targetSuit) {
        this.targetSuit = targetSuit;
        this.cards = new ArrayList<>();
    }

    public Suit getTargetSuit() {
        return targetSuit;
    }

    public ArrayList<Card> getCards() {
        return cards;
    }

    public int getExpectedValue() {
        return cards.isEmpty() ? 1 : getTopCard().getValue() + 1;
    }

    @Override
    public boolean canPlace(Card card) {
        return card != null
                && card.getSuit() == targetSuit
                && card.getValue() == getExpectedValue()
                && card.isFaceUp();
    }

    @Override
    public void addCard(Card card) throws InvalidMoveException {
        if (!canPlace(card)) {
            throw new InvalidMoveException("That card cannot be placed on this foundation.");
        }

        cards.add(card);
    }

    public Card removeTopCard() {
        if (cards.isEmpty()) {
            return null;
        }

        return cards.remove(cards.size() - 1);
    }

    @Override
    public Card getTopCard() {
        return cards.isEmpty() ? null : cards.get(cards.size() - 1);
    }

    @Override
    public void displayPile() {
        String top = cards.isEmpty() ? "Empty pile" : getTopCard().toString();
        System.out.println(targetSuit + " Foundation: " + top);
    }
}