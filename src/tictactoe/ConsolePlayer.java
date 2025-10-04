// author: Prashant Karki
// CS242 - Fall 2025

package tictactoe;

import java.io.PrintStream;
import java.util.Scanner;

// Represents a human player
public class ConsolePlayer implements Player {

    private Scanner scanner;
    private PrintStream out;
    private Board.Piece piece;

    // Constructor
    public ConsolePlayer(Scanner scanner, PrintStream out, Board.Piece piece) {
        this.scanner = scanner;
        this.out = out;
        this.piece = piece;
    }

    @Override
    public void makeNextMove(Board board) {
        boolean validMove = false;

        while (!validMove) {
            // Prompt user for input
            out.println("Player " + piece + ", enter your move");
            out.print("NOTE: Enter row and column (0-2), separated by space: ");

            Board.Position position = parseAndValidateInput();
            if (position != null) { // input is valid
                try {
                    board.playPiece(position, piece);
                    validMove = true; // move successful
                } catch (IllegalMoveException e) {
                    out.println("Invalid move: " + e.getMessage());
                }
            }
            // if position is null, loop continues automatically
        }
    }

     // Parses the user input and validates row and column and
     // return a Position if input is valid; null otherwise
    private Board.Position parseAndValidateInput() {
        String input = scanner.nextLine().trim();
        String[] parts = input.split("\\s+");

        if (parts.length != 2) {
            out.println("Invalid input format. Please enter row and column separated by space.");
            return null;
        }

        try {
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);

            if (row >= 0 && row < Board.MAX_ROWS && col >= 0 && col < Board.MAX_COLUMNS) {
                return new Board.Position(row, col); // valid position
            } else {
                out.println("Invalid position. Row and column must be between 0 and 2.");
                return null;
            }

        } catch (NumberFormatException e) {
            out.println("Invalid input. Please enter numbers only.");
            return null;
        }
    }
}
