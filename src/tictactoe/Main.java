// author: Prashant Karki
// CS242 - Fall 2025

package tictactoe;

import java.util.Scanner;
import java.io.PrintStream;


// creates a new ConsoleInterface, two Players, and starts a game of Tic-Tac-Toe.
public class Main {
    public static void main(String[] args) {
        // Create input/output streams
        Scanner scanner = new Scanner(System.in);
        PrintStream out = System.out;

        // Create console interface
        ConsoleInterface console = new ConsoleInterface(scanner, out);

        out.println("Welcome to Tic Tac Toe!");

        boolean player1IsComputer = console.askIfPlayerShouldBeAComputer(1);
        boolean player2IsComputer = console.askIfPlayerShouldBeAComputer(2);

        // ask if caching should be enabled for computer players
        boolean cachingEnabled = false;
        if (player1IsComputer || player2IsComputer) {
            cachingEnabled = askForCaching(scanner, out);
        }

        // Create players based on user choice
        Player player1 = createPlayer(player1IsComputer, Board.Piece.X, scanner, out, cachingEnabled);
        Player player2 = createPlayer(player2IsComputer, Board.Piece.O, scanner, out, cachingEnabled);


        // Create the game board
        Board board = new Board();

        // Display initial empty board
        console.printBoard(board);

        // Game loop
        Player currentPlayer = player1; // X goes first
        Board.State gameState = board.getGameState();

        while (gameState == Board.State.INCOMPLETE) {
            // Current player makes a move
            currentPlayer.makeNextMove(board);

            // Display the board after the move
            console.printBoard(board);

            // Update game state
            gameState = board.getGameState();

            // Switch players only if game is still incomplete
            if (gameState == Board.State.INCOMPLETE) {
                currentPlayer = (currentPlayer == player1) ? player2 : player1;
            }
        }

        // Display final result
        console.displayGameResult(gameState);

        out.println("Thanks for playing!");
        scanner.close();
    }

    // creates player based on whether it should be human or AI
    private static Player createPlayer(boolean isComputer, Board.Piece piece, Scanner scanner, PrintStream out, boolean cachingEnabled) {
        Player player = null;

        if (isComputer) {
            player = new ComputerPlayer(piece, cachingEnabled);
        } else {
            player = new ConsolePlayer(scanner, out, piece);
        }

        return player;
    }

    // ask if cachning should be enableed for the AI player
    private static boolean askForCaching(Scanner scanner, PrintStream out) {
        boolean cachingEnabled = false;
        boolean validInput = false;

        while (!validInput) {
            out.println("Enable caching for AI players? (yes/no): ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("yes") || input.equals("y")) {
                cachingEnabled = true;
                validInput = true;
            } else if (input.equals("no") || input.equals("n")) {
                cachingEnabled = false;
                validInput = true;
            } else {
                out.println("Invalid input. Please enter 'yes' or 'no'.");
            }
        }

        return cachingEnabled;
    }
}
