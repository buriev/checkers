package ui;

import javax.swing.*;
import ui.screens.HomeScreen;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Классические шашки");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setSize(800, 650);
            frame.setLocationRelativeTo(null);

            HomeScreen homeScreen = new HomeScreen(frame);
            frame.setContentPane(homeScreen);
            frame.setVisible(true);
        });
    }
}
