public enum Suit {
    Hearts("Hearts", "Red", "♥"),
    Diamonds("Diamonds", "Red", "♦"),
    Clubs("Clubs", "Black", "♣"),
    Spades("Spades", "Black", "♠");

    private final String name;
    private final String color;
    private String symbol;

    Suit(String name, String color, String symbol) {
        this.name = name;
        this.color = color;
        this.symbol = symbol;
    }
    public String getName() {
        return name;
    }
    public String getColor() {
        return color;
    }

    public String getSymbol() {
        return symbol;
    }
    @Override
    public String toString() {
        return name;
    }
}
