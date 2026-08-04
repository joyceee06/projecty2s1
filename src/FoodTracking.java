import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class foodTracking extends JFrame {
    private final JPanel mainPanel;
    private final JPanel inputPanel;
    private final JPanel buttonPanel;
    private final JPanel summaryPanel;
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final JLabel descriptionLabel;
    private final JLabel dateLabel;
    private final JLabel foodLabel;
    private final JLabel quantityLabel;
    private final JLabel resultLabel;
    private final JSpinner dateSpinner;
    private final JComboBox<String> foodComboBox;
    private final JTextField quantityField;
    private final JButton calculateButton;
    private final JButton resetButton;
    private final JButton saveButton;
    private final JTextArea summaryArea;
    private final Map<String, Integer> foodCalories;
    private final String dataFile = "food_data.txt";

    public foodTracking() {
        setTitle("Food Tracking");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(12, 20, 45));

        foodCalories = new HashMap<>();
        initializeFoodCalories();

        mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(new Color(12, 20, 45));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(12, 20, 45));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        titleLabel = new JLabel("Food Tracker", SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        subtitleLabel = new JLabel("Track your daily food intake and calories", SwingConstants.CENTER);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(220, 230, 255));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        descriptionLabel = new JLabel("Enter your food details to calculate calories and save them for later.", SwingConstants.CENTER);
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descriptionLabel.setForeground(new Color(220, 230, 255));
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        headerPanel.add(descriptionLabel);

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(new Color(12, 20, 45));

        inputPanel = new JPanel(new GridLayout(5, 2, 12, 12));
        inputPanel.setBackground(new Color(24, 34, 67));
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 105, 255), 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        dateLabel = createStyledLabel("Date:");
        foodLabel = createStyledLabel("Food:");
        quantityLabel = createStyledLabel("Quantity (units):");
        resultLabel = createStyledResultLabel("Total Calories: 0 kCal");

        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy"));
        dateSpinner.setValue(new Date());

        foodComboBox = new JComboBox<>(foodCalories.keySet().toArray(new String[0]));
        foodComboBox.setFont(new Font("SansSerif", Font.PLAIN, 16));
        quantityField = createStyledTextField();

        inputPanel.add(dateLabel);
        inputPanel.add(dateSpinner);
        inputPanel.add(foodLabel);
        inputPanel.add(foodComboBox);
        inputPanel.add(quantityLabel);
        inputPanel.add(quantityField);
        inputPanel.add(new JLabel());
        inputPanel.add(resultLabel);

        buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.setBackground(new Color(24, 34, 67));

        calculateButton = createStyledButton("Calculate");
        resetButton = createStyledButton("Reset");
        saveButton = createStyledButton("Save");

        calculateButton.addActionListener(e -> calculateCalories());
        resetButton.addActionListener(e -> resetFields());
        saveButton.addActionListener(e -> saveData());

        buttonPanel.add(calculateButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(saveButton);

        leftPanel.add(inputPanel, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        summaryPanel = new JPanel(new BorderLayout(8, 8));
        summaryPanel.setBackground(new Color(12, 20, 45));

        JPanel summaryCard = new JPanel(new BorderLayout(8, 8));
        summaryCard.setBackground(new Color(24, 34, 67));
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 105, 255), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel summaryTitle = new JLabel("Recent Food Entries");
        summaryTitle.setForeground(Color.WHITE);
        summaryTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        summaryCard.add(summaryTitle, BorderLayout.NORTH);

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setBackground(new Color(245, 247, 255));
        summaryArea.setForeground(new Color(35, 45, 70));
        summaryArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        summaryArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        summaryCard.add(new JScrollPane(summaryArea), BorderLayout.CENTER);

        summaryPanel.add(summaryCard, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(470);
        splitPane.setDividerSize(6);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(summaryPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        getContentPane().add(mainPanel);
        setResizable(true);
        setLocationRelativeTo(null);
        loadSavedEntries();
        setVisible(true);
    }

    private void initializeFoodCalories() {
        foodCalories.put("Apple", 52);
        foodCalories.put("Banana", 89);
        foodCalories.put("Chicken Breast", 165);
        foodCalories.put("Rice", 130);
        foodCalories.put("Egg", 155);
        foodCalories.put("Milk", 42);
        foodCalories.put("Bread", 265);
        foodCalories.put("Cheese", 402);
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 16));
        label.setForeground(new Color(220, 230, 255));
        return label;
    }

    private JLabel createStyledResultLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(Color.WHITE);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        textField.setBackground(new Color(50, 50, 80));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        textField.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return textField;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(new Color(85, 105, 255));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(65, 85, 235));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(85, 105, 255));
            }
        });
        return button;
    }

    private void calculateCalories() {
        String quantityText = quantityField.getText().trim();
        String selectedFood = (String) foodComboBox.getSelectedItem();

        if (selectedFood == null || quantityText.isEmpty()) {
            showError("Please choose a food and enter a quantity.");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                showError("Quantity must be greater than zero.");
                return;
            }

            int baseCalories = foodCalories.get(selectedFood);
            double totalCalories = baseCalories * quantity;
            resultLabel.setText("Total Calories from Food: " + (int) totalCalories + " kCal");
        } catch (NumberFormatException e) {
            showError("Please enter a valid number for quantity.");
        }
    }

    private void resetFields() {
        dateSpinner.setValue(new Date());
        quantityField.setText("");
        foodComboBox.setSelectedIndex(0);
        resultLabel.setText("Total Calories from Food: 0 kCal");
    }

    private void saveData() {
        String quantityText = quantityField.getText().trim();
        String selectedFood = (String) foodComboBox.getSelectedItem();

        if (selectedFood == null || quantityText.isEmpty()) {
            showError("Please choose a food and enter a quantity before saving.");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                showError("Quantity must be greater than zero.");
                return;
            }

            Date date = (Date) dateSpinner.getValue();
            int baseCalories = foodCalories.get(selectedFood);
            int totalCalories = baseCalories * quantity;
            resultLabel.setText("Total Calories from Food: " + totalCalories + " kCal");

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFile, true))) {
                writer.write("Date: " + new SimpleDateFormat("dd/MM/yyyy").format(date) + "\n");
                writer.write("Food: " + selectedFood + "\n");
                writer.write("Quantity: " + quantity + " units\n");
                writer.write("Total Calories: " + totalCalories + " kCal\n");
                writer.write("\n");
            }

            loadSavedEntries();
            JOptionPane.showMessageDialog(this, "Food entry saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            showError("Please enter a valid number for quantity.");
        } catch (IOException e) {
            showError("Could not save food entry.");
        }
    }

    private void loadSavedEntries() {
        List<String> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            StringBuilder currentEntry = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    if (currentEntry.length() > 0) {
                        entries.add(currentEntry.toString().trim());
                        currentEntry.setLength(0);
                    }
                } else {
                    currentEntry.append(line).append("\n");
                }
            }
            if (currentEntry.length() > 0) {
                entries.add(currentEntry.toString().trim());
            }
        } catch (IOException e) {
            summaryArea.setText("No saved food entries yet.");
            return;
        }

        if (entries.isEmpty()) {
            summaryArea.setText("No saved food entries yet.");
            return;
        }

        int count = Math.min(entries.size(), 5);
        StringBuilder display = new StringBuilder();
        for (int i = entries.size() - count; i < entries.size(); i++) {
            display.append(entries.get(i)).append("\n\n");
        }
        summaryArea.setText(display.toString().trim());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(foodTracking::new);
    }
}
