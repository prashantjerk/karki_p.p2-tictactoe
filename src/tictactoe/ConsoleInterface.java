// author: Prashant Karki
// CS242 - Fall 2025

package tictactoe;

import java.io.PrintStream;
import java.util.Scanner;

// this is the interface for TTT
public class ConsoleInterface {
    private Scanner scanner;
    private PrintStream printer;

    public ConsoleInterface(Scanner scanner, PrintStream printer) {
        this.scanner = scanner;
        this.printer = printer;
    }

    public boolean askIfPlayerShouldBeAComputer(int playerNr) {
        boolean isComputer = false;
        boolean validInput = false;

        while (!validInput) {
            printer.println("Should Player " + playerNr + " be a computer? (yes/no): ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("yes") || input.equals("y")) {
                isComputer = true;
                validInput = true;
            } else if (input.equals("no") || input.equals("n")) {
                isComputer = false;
                validInput = true;
            } else {
                printer.println("Invalid input. Please enter 'yes' or 'no'.");
            }
        }

        return isComputer;
    }

    public void printBoard(Board board) {
        printer.println("\nCurrent Board: ");
        printer.println("   0   1   2");

        for (int row = 0; row < Board.MAX_ROWS; row++) {
            printer.print(row + " ");
            for (int col = 0; col < Board.MAX_COLUMNS; col++) {
                Board.Position pos = new Board.Position(row, col);
                Board.Piece piece = board.getPiece(pos);

                String display;
                if (piece == Board.Piece.X) {
                    display = "X";
                } else if (piece == Board.Piece.O) {
                    display = "O";
                } else {
                    display = " ";
                }

                printer.print(" " + display + " ");
                if (col < Board.MAX_COLUMNS - 1) {
                    printer.print("|");
                }
            }
            printer.println();

            // Print separator line (except after last row)
            if (row < Board.MAX_ROWS - 1) {
                printer.println("  -----------");
            }
        }
        printer.println();
    }

    public void displayGameResult(Board.State state) {
        switch (state) {
            case XWINS:
                printer.println("Game Over! Player X wins!");
                break;
            case OWINS:
                printer.println("Game Over! Player O wins!");
                break;
            case DRAW:
                printer.println("Game Over! It's a draw!");
                break;
            default:
                printer.println("Game ended unexpectedly.");
        }
    }
}
