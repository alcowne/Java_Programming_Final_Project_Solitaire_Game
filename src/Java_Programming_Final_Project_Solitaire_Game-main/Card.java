public class Card {
    private final Suit suit;
    private final int value;

    public Card(Suit suit, int value) {
        this.suit = suit;
        this.value = value;
    }
    public Suit getSuit() {
        return suit;
    }
    public int getValue() {
        return value;
    }
    public String getValueName() {
        return switch (value){
            case 1 -> "A";
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            default -> String.valueOf(value);
        };
    }
    @Override
    public String toString() {
        return "[" + getValueName() + " of " + suit + "]";
    }
}
