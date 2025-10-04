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

        // Create two human players
        Player player1 = new ConsolePlayer(scanner, out, Board.Piece.X);
        Player player2 = new ConsolePlayer(scanner, out, Board.Piece.O);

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
}
