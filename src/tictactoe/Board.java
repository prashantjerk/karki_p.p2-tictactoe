// author: Prashant Karki
// CS242 - Fall 2025

package tictactoe;

import java.util.Arrays;
import java.util.Collection;
import java.util.ArrayList;

// Board for the game
public class Board implements Cloneable {
    public static final int MAX_ROWS = 3;
    public static final int MAX_COLUMNS = 3;

    private Piece[][] board;

    // initialize board with Piece.NONE
    public Board() {
        board = new Piece[MAX_ROWS][MAX_COLUMNS];
        // Initialize all positions to NONE
        for (int row = 0; row < MAX_ROWS; row++) {
            Arrays.fill(board[row], Piece.NONE);
        }
    }

    // returns a clone of the board
    @Override
    public Board clone() {
        Board cloned = new Board();
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLUMNS; col++) {
                cloned.board[row][col] = this.board[row][col];
            }
        }
        return cloned;
    }


    // the boards are considered if they have same pieces in the same positions
    @Override
    public boolean equals(Object otherObject) {
        boolean isEqual = true;

        if (this == otherObject) {
            isEqual = true;
        } else if (otherObject == null || getClass() != otherObject.getClass()) {
            isEqual = false;
        } else {
            Board otherBoard = (Board) otherObject;
            for (int row = 0; row < MAX_ROWS; row++) {
                for (int col = 0; col < MAX_COLUMNS; col++) {
                    if (this.board[row][col] != otherBoard.board[row][col]) {
                        isEqual = false;
                    }
                }
            }
        }

        return isEqual;
    }

    // this hashCode is done assuming 3 possibilities as base-3 values so that each board
    // has a unique hashCode
    @Override
    public int hashCode() {
        int hash = 0;
        int multiplier = 1;
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLUMNS; col++) {
                hash += board[row][col].ordinal() * multiplier;
                multiplier *= 3; // Since we have 3 possible piece values
            }
        }
        return hash;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLUMNS; col++) {
                sb.append(board[row][col]);
                if (col < MAX_COLUMNS - 1) sb.append(" ");
            }
            if (row < MAX_ROWS - 1) sb.append("\n");
        }
        return sb.toString();
    }

    public void playPiece(Position position, Piece piece) throws IllegalMoveException {
        // Validate positon bounds
        if (position.row < 0 || position.row >= MAX_ROWS ||
                position.column < 0 || position.column >= MAX_COLUMNS) {
            throw new IllegalMoveException("Position out of bounds: " + position);
        }

        // check if position already occupied
        if (board[position.row][position.column] != Piece.NONE) {
            throw new IllegalMoveException("Position already occupied: " + position);
        }

        // Check if trying to play NONE piece
        if (piece == Piece.NONE) {
            throw new IllegalMoveException("Cannot play NONE piece");
        }

        // Make the move
        board[position.row][position.column] = piece;
    }

    // retruns the piece at the position
    public Piece getPiece(Position position) {
        return board[position.row][position.column];
    }

    // return the current state of the game
    public State getGameState() {
        State result;

        if (hasWon(Piece.X)) {
            result = State.XWINS;
        } else if (hasWon(Piece.O)) {
            result = State.OWINS;
        } else if (emptyPositions().isEmpty()) {
            result = State.DRAW;
        } else {
            result = State.INCOMPLETE;
        }

        return result;
    }


    // helper method to check if the piece has won the game
    private boolean hasWon(Piece piece) {
        boolean won = false;

        // Check rows
        for (int row = 0; row < MAX_ROWS; row++) {
            if (board[row][0] == piece && board[row][1] == piece && board[row][2] == piece) {
                won = true;
            }
        }

        // Check columns
        for (int col = 0; col < MAX_COLUMNS; col++) {
            if (board[0][col] == piece && board[1][col] == piece && board[2][col] == piece) {
                won = true;
            }
        }

        // Check diagonals
        if (board[0][0] == piece && board[1][1] == piece && board[2][2] == piece) {
            won = true;
        }
        if (board[0][2] == piece && board[1][1] == piece && board[2][0] == piece) {
            won = true;
        }

        return won;
    }


    // return the collection of empty position on the board
    public Collection<Position> emptyPositions() {
        Collection<Position> empty = new ArrayList<>();
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLUMNS; col++) {
                if (board[row][col] == Piece.NONE) {
                    empty.add(new Position(row, col));
                }
            }
        }
        return empty;
    }

    // TTT pieces
    public static enum Piece {
        X, O, NONE
    }

    // this represents the sqaures in the board
    public static class Position implements Cloneable {
        public int row;
        public int column;

        // constructor for the position that takes row and column as arguments
        public Position(int row, int column) {
            this.row = row;
            this.column = column;
        }


        @Override
        public String toString() {
            return row + "," + column;
        }

        // returns true if position has same row and column
        @Override
        public boolean equals(Object otherObject) {
            boolean isEqual = false;

            if (this == otherObject) {
                isEqual = true;
            } else if (otherObject != null && getClass() == otherObject.getClass()) {
                Position position = (Position) otherObject;
                isEqual = (row == position.row && column == position.column);
            }

            return isEqual;
        }

        @Override
        public Position clone() {
            return new Position(row, column);
        }
    }

    public static enum State {
        XWINS, OWINS, DRAW, INCOMPLETE
    }
}