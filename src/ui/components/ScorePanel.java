package ui.components;

import java.awt.*;
import javax.swing.*;

public class ScorePanel extends JPanel {

    private final JLabel blackScoreLabel;
    private final JLabel whiteScoreLabel;

    public ScorePanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        setOpaque(false);

        blackScoreLabel = new JLabel("Чёрные: 0");
        blackScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        blackScoreLabel.setForeground(Color.WHITE);
        add(blackScoreLabel);

        whiteScoreLabel = new JLabel("Белые: 0");
        whiteScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        whiteScoreLabel.setForeground(Color.WHITE);
        add(whiteScoreLabel);
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        super.paintComponent(g);
    }

    public void updateScore(int blackScore, int whiteScore) {
        blackScoreLabel.setText("Чёрные: " + blackScore);
        whiteScoreLabel.setText("Белые: " + whiteScore);
    }
}
