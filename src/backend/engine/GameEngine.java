package backend.engine;

import backend.model.*;
import backend.GameState;

import java.util.List;

public class GameEngine {

    private Board board;
    private Player currentPlayer;
    private final MoveValidator validator;
    private final ComputerPlayer computerPlayer;
    private GameState state;
    private int blackScore;
    private int whiteScore;

    public GameEngine() {
        board = new Board();
        validator = new MoveValidator(board);
        computerPlayer = new ComputerPlayer(validator);
        currentPlayer = Player.BLACK;
        state = GameState.IN_PROGRESS;
        blackScore = 0;
        whiteScore = 0;
    }

    public void resetGame() {
        board = new Board();
        validator.setBoard(board);
        currentPlayer = Player.BLACK;
        state = GameState.IN_PROGRESS;
    }

    public boolean makeMove(Move move) {
        if (state != GameState.IN_PROGRESS || currentPlayer != Player.BLACK) {
            return false;
        }
        if (!validator.isMoveLegal(currentPlayer, move)) {
            return false;
        }

        board.executeMove(move);
        checkGameOver();

        if (state == GameState.IN_PROGRESS) {
            currentPlayer = Player.WHITE;
            makeComputerMove();
        }
        return true;
    }

    private void makeComputerMove() {
        Move computerMove = computerPlayer.findBestMove(Player.WHITE);
        if (computerMove != null) {
            board.executeMove(computerMove);
        }
        checkGameOver();
        if (state == GameState.IN_PROGRESS) {
            currentPlayer = Player.BLACK;
        }
    }

    private void checkGameOver() {
        Player opponent = currentPlayer.opponent();
        List<Move> opponentMoves = validator.getLegalMoves(opponent);

        if (board.pieceCount(currentPlayer) == 0) {
            state = (currentPlayer == Player.BLACK) ? GameState.WHITE_WON : GameState.BLACK_WON;
            updateScore();
        } else if (opponentMoves.isEmpty()) {
            state = (currentPlayer == Player.BLACK) ? GameState.WHITE_WON : GameState.BLACK_WON;
            updateScore();
        }
    }

    private void updateScore() {
        if (state == GameState.BLACK_WON) {
            blackScore++;
        } else if (state == GameState.WHITE_WON) {
            whiteScore++;
        }
    }

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public GameState getState() {
        return state;
    }

    public int getBlackScore() {
        return blackScore;
    }

    public int getWhiteScore() {
        return whiteScore;
    }

    public List<Move> getLegalMoves(int row, int col) {
        return validator.getLegalMoves(currentPlayer).stream()
                .filter(m -> m.fromRow() == row && m.fromCol() == col)
                .toList();
    }
}
