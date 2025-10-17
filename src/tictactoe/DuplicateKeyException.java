package tictactoe;

// thrown if found the key that already exists
public class DuplicateKeyException extends RuntimeException {

    public DuplicateKeyException() {
        super();
    }

    public DuplicateKeyException(String message) {
        super(message);
    }
}
