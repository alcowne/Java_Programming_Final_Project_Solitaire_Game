public interface CardPile {
    boolean canPlace(Card card);
    void addCard(Card card) throws InvalidMoveException;
    Card getTopCard();
    void displayPile();

}
class InvalidMoveException extends Exception {
    public InvalidMoveException(String message) {
        super(message);
    }
}
