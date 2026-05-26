package ui.controllers;

import backend.GameState;
import backend.engine.GameEngine;
import backend.model.*;
import java.util.List;
import ui.screens.GameScreen;

public class GameUIController {

    private final GameEngine gameEngine;
    private final GameScreen gameScreen;
    private Integer selectedRow;
    private Integer selectedCol;
    private List<Move> possibleMoves;

    public GameUIController(GameEngine gameEngine, GameScreen gameScreen) {
        this.gameEngine = gameEngine;
        this.gameScreen = gameScreen;
    }

    public void handleCellClick(int row, int col) {
        if (gameEngine.getState() != GameState.IN_PROGRESS) {
            clearSelection();
            return;
        }

        if (gameEngine.isCaptureInProgress()) {
            if (possibleMoves != null) {
                for (Move move : possibleMoves) {
                    if (move.toRow() == row && move.toCol() == col) {
                        gameScreen.makeMove(move);
                        afterMove();
                        return;
                    }
                }
            }
            return;
        }

        Piece piece = gameEngine.getBoard().get(row, col);

        if (selectedRow == null) {
            if (piece != Piece.EMPTY && piece.belongsTo(gameEngine.getCurrentPlayer())) {
                List<Move> moves = gameEngine.getLegalMoves(row, col);
                if (!moves.isEmpty()) {
                    selectedRow = row;
                    selectedCol = col;
                    possibleMoves = moves;
                    gameScreen.updateUI();
                }
            }
        } else {
            if (row == selectedRow && col == selectedCol) {
                clearSelection();
                gameScreen.updateUI();
            } else if (possibleMoves != null) {
                for (Move move : possibleMoves) {
                    if (move.toRow() == row && move.toCol() == col) {
                        gameScreen.makeMove(move);
                        afterMove();
                        return;
                    }
                }
                clearSelection();
                gameScreen.updateUI();
            }
        }
    }

    private void afterMove() {
        if (gameEngine.isCaptureInProgress()) {
            selectedRow = gameEngine.getCaptureRow();
            selectedCol = gameEngine.getCaptureCol();
            possibleMoves = gameEngine.getLegalMoves(selectedRow, selectedCol);
        } else {
            clearSelection();
        }
        gameScreen.updateUI();
    }

    public void clearSelection() {
        selectedRow = null;
        selectedCol = null;
        possibleMoves = null;
    }

    public Integer getSelectedRow() {
        return selectedRow;
    }

    public Integer getSelectedCol() {
        return selectedCol;
    }

    public List<Move> getPossibleMoves() {
        return possibleMoves;
    }
}
