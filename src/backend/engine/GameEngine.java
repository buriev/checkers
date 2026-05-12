package backend.engine;

import backend.GameState;
import backend.model.*;
import java.util.List;
import java.util.Random;
import ui.screens.GameScreen;

public class GameEngine {

    private Board board;
    private Player currentPlayer;
    private Player humanPlayer;
    private final MoveValidator validator;
    private final ComputerPlayer computerPlayer;
    private GameState state;
    private int blackScore;
    private int whiteScore;
    private final Random random;
    private boolean captureInProgress;
    private int captureRow;
    private int captureCol;

    public GameEngine() {
        random = new Random();
        board = new Board();
        validator = new MoveValidator(board);
        computerPlayer = new ComputerPlayer(validator);
        blackScore = 0;
        whiteScore = 0;
        startNewGame();
    }

    private void startNewGame() {
        humanPlayer = random.nextBoolean() ? Player.BLACK : Player.WHITE;
        currentPlayer = Player.WHITE;
        state = GameState.IN_PROGRESS;
        captureInProgress = false;
        if (currentPlayer != humanPlayer) {
            makeComputerMoveWithDelay();
        }
    }

    public void resetGame() {
        board = new Board();
        validator.setBoard(board);
        startNewGame();
    }

    public boolean makeMove(Move move) {
        if (state != GameState.IN_PROGRESS || currentPlayer != humanPlayer) {
            return false;
        }
        if (captureInProgress) {
            if (move.fromRow() != captureRow || move.fromCol() != captureCol) {
                return false;
            }
            List<Move> continuations = validator.getContinuationMoves(currentPlayer, captureRow, captureCol);
            if (!continuations.contains(move)) {
                return false;
            }
        } else {
            if (!validator.isMoveLegal(currentPlayer, move)) {
                return false;
            }
        }
        performMove(move);
        if (!captureInProgress && state == GameState.IN_PROGRESS && currentPlayer != humanPlayer) {
            new Thread(() -> {
                sleep(random.nextInt(1501) + 500);
                javax.swing.SwingUtilities.invokeLater(() -> {
                    makeComputerMoveWithDelay();
                    if (gameScreen != null) {
                        gameScreen.updateUI();
                    }
                });
            }).start();
        }
        return true;
    }

    private GameScreen gameScreen;

    public void setGameScreen(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    private void makeComputerMoveWithDelay() {
        if (state != GameState.IN_PROGRESS || currentPlayer == humanPlayer) {
            return;
        }
        sleep(random.nextInt(201) + 100);
        makeComputerMove();
        if (gameScreen != null) {
            javax.swing.SwingUtilities.invokeLater(() -> gameScreen.updateUI());
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
        }
    }

    private void performMove(Move move) {
        board.executeMove(move);
        if (move.isJump()) {
            List<Move> continuations = validator.getContinuationMoves(currentPlayer, move.toRow(), move.toCol());
            if (continuations.isEmpty()) {
                captureInProgress = false;
                checkGameOver();
                if (state == GameState.IN_PROGRESS) {
                    currentPlayer = currentPlayer.opponent();
                }
            } else {
                captureInProgress = true;
                captureRow = move.toRow();
                captureCol = move.toCol();
            }
        } else {
            captureInProgress = false;
            checkGameOver();
            if (state == GameState.IN_PROGRESS) {
                currentPlayer = currentPlayer.opponent();
            }
        }
    }

    private void makeComputerMove() {
        while (state == GameState.IN_PROGRESS && currentPlayer != humanPlayer) {
            Move computerMove;
            if (captureInProgress) {
                List<Move> continuations = validator.getContinuationMoves(currentPlayer, captureRow, captureCol);
                if (continuations.isEmpty()) {
                    captureInProgress = false;
                    checkGameOver();
                    if (state == GameState.IN_PROGRESS) {
                        currentPlayer = humanPlayer;
                    }
                    break;
                }
                computerMove = continuations.get(random.nextInt(continuations.size()));
            } else {
                computerMove = computerPlayer.findBestMove(currentPlayer);
                if (computerMove == null) {
                    state = (currentPlayer == Player.BLACK) ? GameState.WHITE_WON : GameState.BLACK_WON;
                    updateScore();
                    break;
                }
            }
            performMove(computerMove);
            if (captureInProgress) {
                sleep(random.nextInt(101) + 100);
            }
        }
    }

    private void checkGameOver() {
        if (captureInProgress) {
            return;
        }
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

    public Player getHumanPlayer() {
        return humanPlayer;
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

    public boolean isCaptureInProgress() {
        return captureInProgress;
    }

    public int getCaptureRow() {
        return captureRow;
    }

    public int getCaptureCol() {
        return captureCol;
    }

    public List<Move> getLegalMoves(int row, int col) {
        if (captureInProgress) {
            if (row == captureRow && col == captureCol) {
                return validator.getContinuationMoves(currentPlayer, row, col);
            }
            return List.of();
        }
        return validator.getLegalMoves(currentPlayer).stream()
                .filter(m -> m.fromRow() == row && m.fromCol() == col)
                .toList();
    }
}
