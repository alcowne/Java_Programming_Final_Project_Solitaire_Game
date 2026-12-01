import java.util.ArrayList;

public class FoundationPile implements CardPile{
    private final Suit targetSuit;
    private final ArrayList<Card> cards;

    public FoundationPile(Suit targetSuit){
        this.targetSuit = targetSuit;
        this.cards = new ArrayList<>();
    }
    public Suit getTargetSuit(){
        return targetSuit;
    }
    public int getExpectedValue(){
        return cards.isEmpty() ? 1 : getTopCard().getValue() + 1;

    }
    @Override
    public boolean canPlace(Card card) {
        if (card == null || card.getSuit() != targetSuit) {
            return false;
        }
        return card.getValue() == getExpectedValue();
    }
    @Override
    public void addCard(Card card) throws InvalidMoveException {
        if (!canPlace(card)) {
            throw new InvalidMoveException( "Invalid move" + getExpectedValue() + " of " + targetSuit);
        }
        cards.add(card);
    }
    @Override
    public Card getTopCard() {
        return cards.isEmpty() ? null : cards.get(cards.size() - 1);
    }
    @Override
    public void displayPile(){
        String top = cards.isEmpty() ? "Empty pile (needs Ace)" : getTopCard().toString();
        System.out.println(targetSuit + "Pile: " + getExpectedValue() + "): " + top);
    }

}
