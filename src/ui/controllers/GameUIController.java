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

        Piece piece = gameEngine.getBoard().get(row, col);

        if (selectedRow == null) {
            selectPiece(row, col, piece);
        } else {
            tryMakeMove(row, col);
        }
    }

    private void selectPiece(int row, int col, Piece piece) {
        if (piece != Piece.EMPTY && piece.belongsTo(gameEngine.getCurrentPlayer())) {
            selectedRow = row;
            selectedCol = col;
            possibleMoves = gameEngine.getLegalMoves(row, col);
            gameScreen.updateUI();
        }
    }

    private void tryMakeMove(int row, int col) {
        if (possibleMoves != null) {
            for (Move move : possibleMoves) {
                if (move.toRow() == row && move.toCol() == col) {
                    gameScreen.makeMove(move);
                    clearSelection();
                    gameScreen.updateUI();
                    return;
                }
            }
        }
        clearSelection();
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
