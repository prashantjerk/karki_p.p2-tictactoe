// @author: Prashant Karki
// CS242 - Fall 2025

package tictactoe;

// thrown when the user makes an illegal move
public class IllegalMoveException extends RuntimeException {
    public IllegalMoveException() {
        super();
    }

    public IllegalMoveException(String message) {
        super(message);
    }
}
