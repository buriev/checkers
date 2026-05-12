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
    private static final String PIECES_PATH = "src/ui/assets/checkers/";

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
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if ((row + col) % 2 == 0) {
                    g.setColor(new Color(238, 203, 173));
                } else {
                    g.setColor(new Color(139, 69, 19));
                }
                g.fillRect(col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    private void drawPossibleMoves(Graphics2D g) {
        GameUIController controller = gameScreen.getController();
        List<Move> possibleMoves = controller.getPossibleMoves();

        if (possibleMoves != null) {
            g.setColor(new Color(0, 255, 0, 100));
            for (Move move : possibleMoves) {
                int x = move.toCol() * CELL_SIZE;
                int y = move.toRow() * CELL_SIZE;
                g.fillOval(x + 20, y + 20, 20, 20);
            }
        }
    }

    private void drawSelection(Graphics2D g) {
        GameUIController controller = gameScreen.getController();
        Integer selectedRow = controller.getSelectedRow();
        Integer selectedCol = controller.getSelectedCol();

        if (selectedRow != null && selectedCol != null) {
            g.setColor(Color.YELLOW);
            g.setStroke(new BasicStroke(3));
            g.drawRect(selectedCol * CELL_SIZE, selectedRow * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
    }

    private void drawPieces(Graphics2D g) {
        Board board = gameScreen.getBoard();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = board.get(row, col);
                if (piece != Piece.EMPTY) {
                    Image img = pieceImages.get(piece.name());
                    if (img != null) {
                        int x = col * CELL_SIZE + 5;
                        int y = row * CELL_SIZE + 5;
                        g.drawImage(img, x, y, this);
                    }
                }
            }
        }
    }

    public void clearSelection() {
        gameScreen.getController().clearSelection();
        repaint();
    }

    private class BoardMouseListener extends MouseAdapter {

        @Override
        public void mouseClicked(MouseEvent e) {
            int row = e.getY() / CELL_SIZE;
            int col = e.getX() / CELL_SIZE;
            if (Board.isValidPosition(row, col)) {
                gameScreen.handleCellClick(row, col);
            }
        }
    }
}
