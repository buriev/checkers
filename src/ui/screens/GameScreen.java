package ui.screens;

import backend.GameState;
import backend.engine.GameEngine;
import backend.model.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import ui.components.ChessBoardPanel;
import ui.components.ScorePanel;
import ui.controllers.GameUIController;

public class GameScreen extends JPanel {

    private final JFrame parentFrame;
    private final GameEngine gameEngine;
    private final GameUIController controller;
    private final ChessBoardPanel boardPanel;
    private final ScorePanel scorePanel;
    private final JLabel currentPlayerLabel;
    private boolean initialized = false;

    public GameScreen(JFrame frame) {
        this.parentFrame = frame;
        this.gameEngine = new GameEngine();
        this.boardPanel = new ChessBoardPanel(this);
        this.scorePanel = new ScorePanel();
        this.controller = new GameUIController(gameEngine, this);

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 220));

        currentPlayerLabel = new JLabel();
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(boardPanel);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        initialized = true;
        SwingUtilities.invokeLater(this::updateUI);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panel.setOpaque(false);
        currentPlayerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(currentPlayerLabel);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 5));
        panel.setOpaque(false);

        panel.add(scorePanel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setOpaque(false);

        JButton newGameButton = new JButton("Новая игра");
        newGameButton.setFont(new Font("Arial", Font.PLAIN, 14));
        newGameButton.addActionListener(e -> resetGame());
        buttonPanel.add(newGameButton);

        JButton homeButton = new JButton("Главное меню");
        homeButton.setFont(new Font("Arial", Font.PLAIN, 14));
        homeButton.addActionListener(e -> goToHome());
        buttonPanel.add(homeButton);

        panel.add(buttonPanel, BorderLayout.CENTER);

        return panel;
    }

    public void handleCellClick(int row, int col) {
        controller.handleCellClick(row, col);
    }

    @Override
    public void updateUI() {
        if (!initialized) {
            return;
        }
        boardPanel.repaint();
        updateCurrentPlayerLabel();
        updateScore();
    }

    private void updateCurrentPlayerLabel() {
        GameState state = gameEngine.getState();
        if (state == GameState.IN_PROGRESS) {
            Player current = gameEngine.getCurrentPlayer();
            Player human = gameEngine.getHumanPlayer();
            String playerColor = human == Player.BLACK ? "Чёрные" : "Белые";
            String turn = current == human ? "Ваш ход" : "Ход компьютера";
            currentPlayerLabel.setText("Вы играете за " + playerColor + ". " + turn);
        } else {
            Player human = gameEngine.getHumanPlayer();
            boolean humanWon = (state == GameState.BLACK_WON && human == Player.BLACK)
                    || (state == GameState.WHITE_WON && human == Player.WHITE);
            String result = humanWon ? "Вы победили!" : "Компьютер победил!";
            currentPlayerLabel.setText(result);
        }
    }

    private void updateScore() {
        scorePanel.updateScore(gameEngine.getBlackScore(), gameEngine.getWhiteScore());
    }

    private void resetGame() {
        gameEngine.resetGame();
        controller.clearSelection();
        updateUI();
    }

    private void goToHome() {
        parentFrame.setContentPane(new HomeScreen(parentFrame));
        parentFrame.revalidate();
    }

    public Board getBoard() {
        return gameEngine.getBoard();
    }

    public Player getHumanPlayer() {
        return gameEngine.getHumanPlayer();
    }

    public List<Move> getLegalMoves(int row, int col) {
        return gameEngine.getLegalMoves(row, col);
    }

    public boolean makeMove(Move move) {
        return gameEngine.makeMove(move);
    }

    public GameState getGameState() {
        return gameEngine.getState();
    }

    public GameUIController getController() {
        return controller;
    }
}
