package ui.components;

import java.awt.*;
import javax.swing.*;

public class ScorePanel extends JPanel {

    private final JLabel blackScoreLabel;
    private final JLabel whiteScoreLabel;

    public ScorePanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 20, 5));
        setOpaque(false);

        blackScoreLabel = new JLabel("Чёрные: 0");
        blackScoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        add(blackScoreLabel);

        whiteScoreLabel = new JLabel("Белые: 0");
        whiteScoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        add(whiteScoreLabel);
    }

    public void updateScore(int blackScore, int whiteScore) {
        blackScoreLabel.setText("Чёрные: " + blackScore);
        whiteScoreLabel.setText("Белые: " + whiteScore);
    }
}
