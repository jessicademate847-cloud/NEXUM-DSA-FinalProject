package NEXUM;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SplashScreen extends JWindow {
    private static final Color PRIMARY_TEAL = new Color(13, 71, 79);
    private static final Color ACCENT_GOLD = new Color(235, 168, 52);

    public SplashScreen(Runnable onComplete) {
        setSize(520, 300);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBackground(PRIMARY_TEAL);
        content.setBorder(new EmptyBorder(30, 35, 25, 35));

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        JLabel brandLabel = new JLabel("NEXUM");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brandLabel.setForeground(ACCENT_GOLD);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("SAKAYSYNC");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Boac Jeepney Terminal Queue & Ticketing System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(210, 230, 232));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel taglineLabel = new JLabel("\"Connect with the best, we handle the rest\"");
        taglineLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        taglineLabel.setForeground(ACCENT_GOLD);
        taglineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(brandLabel);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(titleLabel);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(subtitleLabel);
        centerPanel.add(Box.createVerticalStrut(14));
        centerPanel.add(taglineLabel);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(ACCENT_GOLD);
        progressBar.setBackground(new Color(25, 95, 105));
        progressBar.setPreferredSize(new Dimension(0, 22));

        content.add(centerPanel, BorderLayout.CENTER);
        content.add(progressBar, BorderLayout.SOUTH);
        setContentPane(content);

        Timer timer = new Timer(25, null);
        timer.addActionListener(e -> {
            int val = progressBar.getValue() + 2;
            progressBar.setValue(val);
            if (val >= 100) {
                timer.stop();
                dispose();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        timer.start();
    }
}
