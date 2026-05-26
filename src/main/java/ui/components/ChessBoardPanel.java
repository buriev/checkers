package ui.components;

import backend.model.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import ui.controllers.GameUIController;
import ui.screens.GameScreen;

public class ChessBoardPanel extends JPanel {

    private static final int CELL_SIZE = 60;
    private static final int BOARD_SIZE = Board.SIZE;
    private static final String PIECES_PATH = "src/main/resources/assets/checkers/";
    private static final Color WHITE_CELL_COLOR = new Color(200, 210, 220);
    private static final Color BLACK_CELL_COLOR = new Color(130, 135, 140);
    private static final Color SELECTION_COLOR = new Color(73, 184, 68);
    private static final Color POSSIBLE_MOVE_COLOR = new Color(0, 0, 0, 100);

    private final GameScreen gameScreen;
    private final Map<String, Image> pieceImages;

    public ChessBoardPanel(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
        this.pieceImages = new HashMap<>();
        setPreferredSize(new Dimension(CELL_SIZE * BOARD_SIZE, CELL_SIZE * BOARD_SIZE));
        loadPieceImages();
        addMouseListener(new BoardMouseListener());
    }

    private void loadPieceImages() {
        pieceImages.put("BLACK_DEFAULT", loadImage("black-default.png"));
        pieceImages.put("BLACK_QUEEN", loadImage("black-queen.png"));
        pieceImages.put("WHITE_DEFAULT", loadImage("white-default.png"));
        pieceImages.put("WHITE_QUEEN", loadImage("white-queen.png"));
    }

    private Image loadImage(String fileName) {
        try {
            BufferedImage img = ImageIO.read(new File(PIECES_PATH + fileName));
            return img.getScaledInstance(CELL_SIZE - 10, CELL_SIZE - 10, Image.SCALE_SMOOTH);
        } catch (IOException e) {
            System.err.println("Cannot load image: " + fileName);
            return null;
        }
    }

    private boolean shouldFlipBoard() {
        return gameScreen.getHumanPlayer() == Player.BLACK;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        drawBoard(g2d);
        drawPossibleMoves(g2d);
        drawSelection(g2d);
        drawPieces(g2d);
    }

    private void drawBoard(Graphics2D g) {
        for (int displayRow = 0; displayRow < BOARD_SIZE; displayRow++) {
            for (int displayCol = 0; displayCol < BOARD_SIZE; displayCol++) {
                int actualRow = toActualRow(displayRow);
                int actualCol = toActualCol(displayCol);
                if ((actualRow + actualCol) % 2 == 0) {
                    g.setColor(WHITE_CELL_COLOR);
                } else {
                    g.setColor(BLACK_CELL_COLOR);
                }
                g.fillRect(displayCol * CELL_SIZE, displayRow * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    private void drawPossibleMoves(Graphics2D g) {
        GameUIController controller = gameScreen.getController();
        List<Move> possibleMoves = controller.getPossibleMoves();

        if (possibleMoves != null) {
            g.setColor(POSSIBLE_MOVE_COLOR);
            for (Move move : possibleMoves) {
                int displayRow = toDisplayRow(move.toRow());
                int displayCol = toDisplayCol(move.toCol());
                int x = displayCol * CELL_SIZE;
                int y = displayRow * CELL_SIZE;
                g.fillOval(x + 20, y + 20, 20, 20);
            }
        }
    }

    private void drawSelection(Graphics2D g) {
        GameUIController controller = gameScreen.getController();
        Integer selectedRow = controller.getSelectedRow();
        Integer selectedCol = controller.getSelectedCol();

        if (selectedRow != null && selectedCol != null) {
            g.setColor(SELECTION_COLOR);
            g.setStroke(new BasicStroke(3));
            int displayRow = toDisplayRow(selectedRow);
            int displayCol = toDisplayCol(selectedCol);
            g.drawRect(displayCol * CELL_SIZE, displayRow * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
    }

    private void drawPieces(Graphics2D g) {
        Board board = gameScreen.getBoard();
        for (int actualRow = 0; actualRow < BOARD_SIZE; actualRow++) {
            for (int actualCol = 0; actualCol < BOARD_SIZE; actualCol++) {
                Piece piece = board.get(actualRow, actualCol);
                if (piece != Piece.EMPTY) {
                    Image img = pieceImages.get(piece.name());
                    if (img != null) {
                        int displayRow = toDisplayRow(actualRow);
                        int displayCol = toDisplayCol(actualCol);
                        int x = displayCol * CELL_SIZE + 5;
                        int y = displayRow * CELL_SIZE + 5;
                        g.drawImage(img, x, y, this);
                    }
                }
            }
        }
    }

    private int toDisplayRow(int actualRow) {
        return shouldFlipBoard() ? BOARD_SIZE - 1 - actualRow : actualRow;
    }

    private int toDisplayCol(int actualCol) {
        return shouldFlipBoard() ? BOARD_SIZE - 1 - actualCol : actualCol;
    }

    private int toActualRow(int displayRow) {
        return shouldFlipBoard() ? BOARD_SIZE - 1 - displayRow : displayRow;
    }

    private int toActualCol(int displayCol) {
        return shouldFlipBoard() ? BOARD_SIZE - 1 - displayCol : displayCol;
    }

    public void clearSelection() {
        gameScreen.getController().clearSelection();
        repaint();
    }

    private class BoardMouseListener extends MouseAdapter {

        @Override
        public void mouseClicked(MouseEvent e) {
            int displayRow = e.getY() / CELL_SIZE;
            int displayCol = e.getX() / CELL_SIZE;

            int actualRow = toActualRow(displayRow);
            int actualCol = toActualCol(displayCol);

            if (Board.isValidPosition(actualRow, actualCol)) {
                gameScreen.handleCellClick(actualRow, actualCol);
            }
        }
    }
}
