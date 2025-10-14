// @author - Prashant Karki
// CS242 - Fall2025
package tictactoe;

import java.util.Collection;

// this class makes AI functional
public class ComputerPlayer implements Player {
    private Board.Piece piece;
    private ULHashMap<Board, Board.Position> cache;
    private boolean cachingEnabled;

    // constructor of ComputerPlayer
    public ComputerPlayer(Board.Piece piece) {
        this.piece = piece;
        this.cachingEnabled = false;
        this.cache = null;
    }

    //constructor the caching part of the project
    public ComputerPlayer(Board.Piece piece, boolean cachingEnabled) {
        this.piece = piece;
        this.cachingEnabled = cachingEnabled;
        if (cachingEnabled) {
            this.cache = new ULHashMap<>();
        } else {
            this.cache = null;
        }
    }

    // makes single next move for the piece in the given `board`
    @Override
    public void makeNextMove(Board board) {
        Board.Position bestMove = findBestMove(board);

        try {
            board.playPiece(bestMove, piece);
        } catch (IllegalMoveException e) {
            // this is for the debug purpose as this should never be printed
            System.err.println("Error in AI move calculation: " + e.getMessage());
        }
    }

    // find the best move using minimax algorithm
    private Board.Position findBestMove(Board board) {
        if (cachingEnabled && cache.containsKey(board)) {
            return cache.lookup(board);
        }

        Collection<Board.Position> emptyPositions = board.emptyPositions();
        Board.Position bestPosition = null;
        int bestValue = 0;
        boolean firstMove = true;

        // Evaluate all possible moves
        for (Board.Position position : emptyPositions) {
            Board clonedBoard = board.clone();
            boolean moveSuccessful = false;

            try {
                clonedBoard.playPiece(position, piece);
                moveSuccessful = true;
            } catch (IllegalMoveException e) {
                // this is for the debug purpose as this should never be printed
                System.err.println("Unexpected IllegalMoveException" + e.getMessage());
            }

            if (moveSuccessful) {
                int moveValue = minimax(clonedBoard, getOpponentPiece(piece));

                // Update best move based on maximizing or minimizing
                if (firstMove) {
                    bestPosition = position;
                    bestValue = moveValue;
                    firstMove = false;
                } else {
                    boolean shouldUpdate = false;
                    if (piece == Board.Piece.X) {
                        // X maximizes
                        shouldUpdate = (moveValue > bestValue);
                    } else {
                        // O minimizes
                        shouldUpdate = (moveValue < bestValue);
                    }

                    if (shouldUpdate) {
                        bestPosition = position;
                        bestValue = moveValue;
                    }
                }
            }
        }

        // Store in cache if caching is enabled
        if (cachingEnabled && bestPosition != null) {
            cache.put(board.clone(), bestPosition);
        }

        return bestPosition;
    }

    // minimax algorithm and returns the evaluation score for each step
    private int minimax(Board board, Board.Piece currentPiece) {
        Board.State gameState = board.getGameState();
        int result = 0;

        // Base case: game is over
        if (gameState == Board.State.XWINS) {
            result = 1;
        } else if (gameState == Board.State.OWINS) {
            result = -1;
        } else if (gameState == Board.State.DRAW) {
            result = 0;
        } else {
            // Recursive case: game continues
            result = evaluateAllMoves(board, currentPiece);
        }

        return result;
    }

    // evaluate all the moves for the currentPiece in the given board
    private int evaluateAllMoves(Board board, Board.Piece currentPiece) {
        Collection<Board.Position> emptyPositions = board.emptyPositions();
        int bestValue = 0;
        boolean firstMove = true;

        for (Board.Position position : emptyPositions) {
            Board clonedBoard = board.clone();
            boolean moveSuccessful = false;

            try {
                clonedBoard.playPiece(position, currentPiece);
                moveSuccessful = true;
            } catch (IllegalMoveException e) {
                // this is for the debug purpose as this should never be printed
                System.err.println("Unexpected IllegalMoveException" + e.getMessage());
            }

            if (moveSuccessful) {
                int moveValue = minimax(clonedBoard, getOpponentPiece(currentPiece));

                if (firstMove) {
                    bestValue = moveValue;
                    firstMove = false;
                } else {
                    boolean shouldUpdate = false;
                    if (currentPiece == Board.Piece.X) {
                        // X maximizes
                        shouldUpdate = (moveValue > bestValue);
                    } else {
                        // O minimizes
                        shouldUpdate = (moveValue < bestValue);
                    }

                    if (shouldUpdate) {
                        bestValue = moveValue;
                    }
                }
            }
        }

        return bestValue;
    }


    // gets opponent piece
    private Board.Piece getOpponentPiece(Board.Piece currentPiece) {
        Board.Piece opponent = Board.Piece.NONE;

        if (currentPiece == Board.Piece.X) {
            opponent = Board.Piece.O;
        } else if (currentPiece == Board.Piece.O) {
            opponent = Board.Piece.X;
        }

        return opponent;
    }
}