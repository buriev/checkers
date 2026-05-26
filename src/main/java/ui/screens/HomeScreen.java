package ui.screens;

import java.awt.*;
import java.nio.file.Paths;
import javax.swing.*;

public class HomeScreen extends JPanel {

    private final JFrame parentFrame;
    private static final String BACKGROUND_PATH
            = "src/main/resources/assets/images/home_screen_background.jpeg";
    private Image backgroundImage;

    public HomeScreen(JFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        loadBackgroundImage();
        addButtons();
    }

    private void loadBackgroundImage() {
        try {
            ImageIcon bgIcon = new ImageIcon(Paths.get(BACKGROUND_PATH).toAbsolutePath().toString());
            backgroundImage = bgIcon.getImage().getScaledInstance(800, 650, Image.SCALE_SMOOTH);
        } catch (Exception e) {
            backgroundImage = null;
        }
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

    private void addButtons() {
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JButton playButton = createStyledButton("Играть с компьютером");
        playButton.addActionListener(e -> startGame());
        gbc.gridy = 0;
        buttonPanel.add(playButton, gbc);

        JButton exitButton = createStyledButton("Выход");
        exitButton.addActionListener(e -> System.exit(0));
        gbc.gridy = 1;
        buttonPanel.add(exitButton, gbc);

        add(buttonPanel, new GridBagConstraints());
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(250, 50));
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        return button;
    }

    private void startGame() {
        parentFrame.setContentPane(new GameScreen(parentFrame));
        parentFrame.revalidate();
    }
}
