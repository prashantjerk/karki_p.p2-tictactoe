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
            out.println("Player " + piece + ", enter your move:");
            out.println("Enter row and column (0-2), separated by space: ");

            try {
                // get user input
                String input = scanner.nextLine().trim();
                String[] parts = input.split("\\s+");

                if (parts.length != 2) {
                    out.println("Invalid input format. Please enter row and column separated by space.");
                } else {
                    int row = Integer.parseInt(parts[0]);
                    int col = Integer.parseInt(parts[1]);

                    // validate bounds
                    if (row < 0 || row >= Board.MAX_ROWS || col < 0 || col >= Board.MAX_COLUMNS) {
                        out.println("Invalid position. Row and column must be between 0 and 2.");
                    } else {
                        Board.Position position = new Board.Position(row, col);

                        // try to make the move
                        board.playPiece(position, piece);
                        validMove = true;
                    }
                }
            } catch (NumberFormatException e) {
                out.println("Invalid input. Please enter numbers only.");
            } catch (IllegalMoveException e) {
                out.println("Invalid move: " + e.getMessage());
            }
        }
    }
}
