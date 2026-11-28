public enum Suit {
    Hearts("Hearts", "Red"),
    Diamonds("Diamonds", "Red"),
    Clubs("Clubs", "Black"),
    Spades("Spades", "Black");

    private final String name;
    private final String color;

    Suit(String name, String color) {
        this.name = name;
        this.color = color;
    }
    public String getName() {
        return name;
    }
    public String getColor() {
        return color;
    }
    @Override
    public String toString() {
        return name;
    }
}
