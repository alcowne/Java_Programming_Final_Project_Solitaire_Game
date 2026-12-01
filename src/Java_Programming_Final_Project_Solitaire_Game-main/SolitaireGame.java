import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class SolitaireGame {
    private final ArrayList<Card> deck;
    private final ArrayList<FoundationPile> foundations;
    private int movesLeft;
    private int drawCount;

    public SolitaireGame(String difficulty){
        this.deck = new ArrayList<>();
        this.foundations = new ArrayList<>();
        setupDifficulty(difficulty);
        initializeGame();
    }
    private void setupDifficulty(String difficulty){
        if (difficulty == null){
            difficulty = "medium";
        }
        switch (difficulty.trim().toLowerCase()){
            case "easy":
                movesLeft = 100;
                drawCount = 1;
                break;
            case  "medium":
                movesLeft = 70;
                drawCount = 2;
                break;
            case "hard":
            default:
                movesLeft = 40;
                drawCount = 3;
                break;
        }
    }
    private void initializeGame(){
        for (Suit suit : Suit.values()){
            foundations.add(new FoundationPile(suit));
        for (int value = 1; value <= 13; value++){
            deck.add(new Card(suit, value));
        }
        }
        Collections.shuffle(deck);
    }
    public Card getCurrentCard(){
        return deck.isEmpty() ? null : deck.get(0);
    }
    public int getMovesLeft(){
        return movesLeft;
    }
    public int getDeckSize(){
        return deck.size();
    }
    public ArrayList<FoundationPile> getFoundations(){
        return foundations;
    }
    public void placeCurrentCard() throws InvalidMoveException{
        if (deck.isEmpty()){
            throw new InvalidMoveException("No cards left in this deck.");
        }
        Card currentCard = deck.get(0);
        FoundationPile targetPile = findFoundationForSuit(currentCard.getSuit());
        targetPile.addCard(currentCard);
        deck.remove(0);
        movesLeft--;
    }
    public void cycleDeck(){
        if (deck.isEmpty()){
            return;
        }
    }

    private FoundationPile findFoundationForSuit(Suit suit){
        for (FoundationPile foundationPile : foundations){
            if (foundationPile.getTargetSuit() == suit){
                return foundationPile;
            }
        }
        return foundations.get(0);
    }
    public boolean isWon(){
        return deck.isEmpty();
    }
    public boolean isGameOver(){
        return movesLeft <= 0 || deck.isEmpty();
    }
    public void play(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("♥ ♦ ♣ ♠ SOLITAIRE STARTED ♥ ♦ ♣ ♠");
        while (!isGameOver()){
            System.out.println("\nMoves left: " + movesLeft + " | Cards drawed: " + deck.size());
            for (FoundationPile pile : foundations){
                pile.displayPile();
            }
            System.out.println("\nCurrent card: " + getCurrentCard());
            System.out.println("[1] Place on foundation | [2] Cycle deck | [0] Quit");
            System.out.println("Choose an option: ");

            if (!scanner.hasNextInt()){
                System.out.println("Invalid input. Please try again.");
                scanner.next();
                continue;
            }
            int choice = scanner.nextInt();
            if (choice == 0){
                break;
            } else if (choice == 1){
                try{
                    placeCurrentCard();
                    System.out.println("Card placed successfully!");
                } catch (InvalidMoveException e){
                    System.out.println("Invalid input: " + e.getMessage());
                }
            } else if (choice == 2){
                cycleDeck();
            } else {
                System.out.println("Invalid input. Please try again.");
                }

        }
        if (isWon()) {
            System.out.println("\nCongrulations! You win! You cleared the entire deck!");
        } else{
            System.out.println("\nGame over! You lost!");
        }
        scanner.close();

    }
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        System.out.print("Choose an option: easy, medium, hard");
        String difficulty = sc.nextLine();
        SolitaireGame game = new SolitaireGame(difficulty);
        game.play();
        sc.close();
    }
}