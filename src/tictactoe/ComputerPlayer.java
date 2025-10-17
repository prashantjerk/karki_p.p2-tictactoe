// author: Prashant Karki
// CS242 - Fall 2025

package tictactoe;

import java.util.Collection;

// this is the AI player
public class ComputerPlayer implements Player {

    // helper class to store the position and the value for the hashmap, later used as key value
    private static class MoveValue {
        Board.Position position;
        int value;

        MoveValue(Board.Position position, int value) {
            this.position = position;
            this.value = value;
        }
    }

    private Board.Piece piece;
    private ULHashMap<Board, MoveValue> cache;
    private boolean cachingEnabled;

    // AI without caching
    public ComputerPlayer(Board.Piece piece) {
        this.piece = piece;
        this.cachingEnabled = false;
        this.cache = null;
    }

    // AI with caching enabled
    public ComputerPlayer(Board.Piece piece, boolean cachingEnabled) {
        this.piece = piece;
        this.cachingEnabled = cachingEnabled;
        if (cachingEnabled) {
            this.cache = new ULHashMap<>(6000);
        } else {
            this.cache = null;
        }
    }

    // AI makes the move
    @Override
    public void makeNextMove(Board board) {
        // evaluate the best move with minimax algorithm
        MoveValue result = getBestMoveWithValue(board, piece);

        if (result != null && result.position != null) {
            try {
                board.playPiece(result.position, piece);
            } catch (IllegalMoveException e) {
                // Should never happen if minimax is correct
                System.err.println("Error in AI move calculation: " + e.getMessage());
            }
        }
    }


    // this is entry point for caching and returns the best MoveValue
    private MoveValue getBestMoveWithValue(Board board, Board.Piece currentPiece) {
        MoveValue result = null;

        // Check if the current board state is calculated for in the cache
        if (cachingEnabled && cache.containsKey(board)) {
            result = cache.lookup(board);
        } else {
            Board.State gameState = board.getGameState();

            // Base case: game is over, no move to make
            if (gameState != Board.State.INCOMPLETE) {
                result = new MoveValue(null, getStateValue(gameState));
            } else {
                // recursive case: evaluate all possible moves
                result = findBestMove(board, currentPiece);
            }

            // Store in cache if caching is enabled
            if (cachingEnabled && result != null) {
                cache.put(board.clone(), result);
            }
        }

        return result;
    }

    // finds best move using recursion and returns the best move
    private MoveValue findBestMove(Board board, Board.Piece currentPiece) {
        Collection<Board.Position> emptyPositions = board.emptyPositions();
        Board.Position bestPosition = null;
        int bestValue = 0;
        boolean firstMove = true;

        // evaluate all possible moves
        for (Board.Position position : emptyPositions) {
            Board clonedBoard = board.clone();
            boolean moveSuccessful = false;

            // attempt to place piece at current position
            try {
                clonedBoard.playPiece(position, currentPiece);
                moveSuccessful = true;
            } catch (IllegalMoveException e) {
                // should never happen - for debugging only
                System.err.println("Unexpected IllegalMoveException: " + e.getMessage());
            }

            // process the move if it was succesful
            if (moveSuccessful) {
                // recursively get the value of this move from opponent's perspective
                Board.Piece opponent = getOpponentPiece(currentPiece);
                MoveValue opponentMove = getBestMoveWithValue(clonedBoard, opponent);
                int moveValue = 0;
                if (opponentMove != null) {
                    moveValue = opponentMove.value;
                }

                // update best move if this is the first move evaluated
                    if (firstMove) {
                    bestPosition = position;
                    bestValue = moveValue;
                    firstMove = false;
                } else {
                    // determine if current move is better than best so far
                    boolean shouldUpdate = false;
                    if (currentPiece == Board.Piece.X) {
                        // X maximizes
                        shouldUpdate = (moveValue > bestValue);
                    } else {
                        // O minimizes toward negative values
                        shouldUpdate = (moveValue < bestValue);
                    }

                    // update best position and value if improvement found
                    if (shouldUpdate) {
                        bestPosition = position;
                        bestValue = moveValue;
                    }
                }
            }
        }

        return new MoveValue(bestPosition, bestValue);
    }

    // converts game state into numerical value
    private int getStateValue(Board.State state) {
        int value = 0;

        if (state == Board.State.XWINS) {
            value = 1;
        } else if (state == Board.State.OWINS) {
            value = -1;
        } else if (state == Board.State.DRAW) {
            value = 0;
        }

        return value;
    }

    // for oppenents piece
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