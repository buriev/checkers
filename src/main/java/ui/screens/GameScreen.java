package ui.screens;

import backend.GameState;
import backend.engine.GameEngine;
import backend.model.*;
import java.awt.*;
import java.nio.file.Paths;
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
    private Image backgroundImage;
    private static final String BACKGROUND_PATH = "src/main/resources/assets/images/game_screen_background.jpeg";

    public GameScreen(JFrame frame) {
        this.parentFrame = frame;
        this.gameEngine = new GameEngine();
        this.boardPanel = new ChessBoardPanel(this);
        this.scorePanel = new ScorePanel();
        this.controller = new GameUIController(gameEngine, this);
        gameEngine.setGameScreen(this);

        setLayout(new BorderLayout(10, 10));
        loadBackgroundImage();

        currentPlayerLabel = new JLabel();
        currentPlayerLabel.setForeground(Color.WHITE);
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(new Color(34, 139, 34));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void loadBackgroundImage() {
        try {
            ImageIcon bgIcon = new ImageIcon(Paths.get(BACKGROUND_PATH).toAbsolutePath().toString());
            backgroundImage = bgIcon.getImage();
        } catch (Exception e) {
            backgroundImage = null;
        }
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panel.setOpaque(false);
        panel.setBackground(new Color(0, 0, 0, 120));

        JPanel innerPanel = new JPanel();
        innerPanel.setBackground(new Color(0, 0, 0, 120));
        currentPlayerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        innerPanel.add(currentPlayerLabel);

        panel.add(innerPanel);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        scorePanel.setBackground(new Color(0, 0, 0, 120));
        scorePanel.setOpaque(true);
        panel.add(scorePanel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setOpaque(false);

        JButton newGameButton = createStyledButton("Новая игра");
        newGameButton.addActionListener(e -> resetGame());
        buttonPanel.add(newGameButton);

        JButton homeButton = createStyledButton("Главное меню");
        homeButton.addActionListener(e -> goToHome());
        buttonPanel.add(homeButton);

        JPanel buttonBackground = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonBackground.setBackground(new Color(0, 0, 0, 120));
        buttonBackground.add(buttonPanel);
        panel.add(buttonBackground, BorderLayout.CENTER);

        return panel;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(200, 40));
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        return button;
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
