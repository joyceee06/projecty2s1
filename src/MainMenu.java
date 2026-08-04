import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {
    private final JPanel mainPanel;
    private final JPanel buttonPanel;
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final JLabel descriptionLabel;

    public MainMenu() {
        setTitle("Fitness Management System");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(12, 20, 45));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));

        titleLabel = new JLabel("Fitness Management System");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 40));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));

        subtitleLabel = new JLabel("Your Personal Fitness Dashboard");
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(220, 230, 255));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        descriptionLabel = new JLabel("Track workouts, meals, progress, and generate reports.");
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        descriptionLabel.setForeground(new Color(220, 230, 255));
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBackground(new Color(24, 34, 67));
        buttonPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 105, 255), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        buttonPanel.setMaximumSize(new Dimension(760, 320));

        JButton workoutButton = createStyledButton("Workout Tracking", new Color(85, 105, 255));
        JButton foodButton = createStyledButton("Food Tracking", new Color(85, 105, 255));
        JButton progressButton = createStyledButton("Progress Tracking", new Color(85, 105, 255));
        JButton reportButton = createStyledButton("Monthly Report", new Color(85, 105, 255));

        workoutButton.addActionListener(e -> new workoutTracking());
        foodButton.addActionListener(e -> new foodTracking());
        progressButton.addActionListener(e -> new progressTracking());
        reportButton.addActionListener(e -> new MonthlyReport());

        buttonPanel.add(workoutButton);
        buttonPanel.add(foodButton);
        buttonPanel.add(progressButton);
        buttonPanel.add(reportButton);

        mainPanel.add(titleLabel);
        mainPanel.add(subtitleLabel);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(buttonPanel);

        getContentPane().add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainMenu::new);
    }
}
