package ui.components;

import java.awt.*;
import javax.swing.*;

public class ScorePanel extends JPanel {

    private final JLabel blackScoreLabel;
    private final JLabel whiteScoreLabel;

    public ScorePanel() {
        setPreferredSize(new Dimension(150, 100));
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createEtchedBorder());
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 10, 5, 10);

        JLabel title = new JLabel("Счёт");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridy = 0;
        add(title, gbc);

        blackScoreLabel = new JLabel("Чёрные: 0");
        blackScoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        add(blackScoreLabel, gbc);

        whiteScoreLabel = new JLabel("Белые: 0");
        whiteScoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 2;
        add(whiteScoreLabel, gbc);
    }

    public void updateScore(int blackScore, int whiteScore) {
        blackScoreLabel.setText("Чёрные: " + blackScore);
        whiteScoreLabel.setText("Белые: " + whiteScore);
    }
}
