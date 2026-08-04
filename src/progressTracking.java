import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class progressTracking extends JFrame {
    private final JTextField weightField;
    private final JTextField chestField;
    private final JTextField waistField;
    private final JTextField hipField;
    private final JTextArea summaryArea;
    private final DefaultTableModel tableModel;
    private final String dataFile = "progress_data.txt";

    public progressTracking() {
        super("Health Progress Tracker");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 620);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(12, 20, 45));

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(new Color(12, 20, 45));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(12, 20, 45));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel("Health Progress Tracker", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Log your body measurements and watch your progress grow", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(220, 230, 255));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(new Color(12, 20, 45));

        JPanel formPanel = new JPanel(new BorderLayout(10, 10));
        formPanel.setBackground(new Color(24, 34, 67));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 105, 255), 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        inputPanel.setBackground(new Color(24, 34, 67));

        JLabel dateLabel = createLabel("Date:");
        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy"));
        dateSpinner.setValue(new Date());
        inputPanel.add(dateLabel);
        inputPanel.add(dateSpinner);

        inputPanel.add(createLabel("Weight (kg):"));
        weightField = new JTextField();
        styleTextField(weightField);
        inputPanel.add(weightField);

        inputPanel.add(createLabel("Chest (cm):"));
        chestField = new JTextField();
        styleTextField(chestField);
        inputPanel.add(chestField);

        inputPanel.add(createLabel("Waist (cm):"));
        waistField = new JTextField();
        styleTextField(waistField);
        inputPanel.add(waistField);

        inputPanel.add(createLabel("Hip (cm):"));
        hipField = new JTextField();
        styleTextField(hipField);
        inputPanel.add(hipField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(new Color(24, 34, 67));
        JButton addButton = createActionButton("Add Entry", new Color(85, 105, 255));
        JButton clearButton = createActionButton("Clear Fields", new Color(120, 135, 255));
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);

        formPanel.add(inputPanel, BorderLayout.CENTER);
        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        leftPanel.add(formPanel, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(new String[]{"Date", "Weight", "Chest", "Waist", "Hip"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(24, 34, 67));
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 105, 255), 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(12, 20, 45));

        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));
        tablePanel.setBackground(new Color(12, 20, 45));
        JLabel tableLabel = new JLabel("Recent Entries");
        tableLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        tableLabel.setForeground(new Color(220, 230, 255));
        tablePanel.add(tableLabel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setBackground(new Color(245, 247, 255));
        summaryArea.setForeground(new Color(35, 45, 70));
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 105, 255), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        summaryArea.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel summaryPanel = new JPanel(new BorderLayout(8, 8));
        summaryPanel.setBackground(new Color(12, 20, 45));
        JLabel summaryLabel = new JLabel("Progress Summary");
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        summaryLabel.setForeground(new Color(220, 230, 255));
        summaryPanel.add(summaryLabel, BorderLayout.NORTH);
        summaryPanel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);

        JPanel summaryColumn = new JPanel(new GridLayout(2, 1, 10, 10));
        summaryColumn.setBackground(new Color(12, 20, 45));
        summaryColumn.add(tablePanel);
        summaryColumn.add(summaryPanel);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(470);
        splitPane.setDividerSize(6);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(summaryColumn);

        addButton.addActionListener(e -> addEntry(dateSpinner));
        clearButton.addActionListener(e -> clearFields(dateSpinner));

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        loadEntriesFromFile();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(Color.WHITE);
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBackground(Color.WHITE);
        field.setForeground(new Color(35, 45, 70));
        field.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        return button;
    }

    private void addEntry(JSpinner dateSpinner) {
        String weight = weightField.getText().trim();
        String chest = chestField.getText().trim();
        String waist = waistField.getText().trim();
        String hip = hipField.getText().trim();

        if (weight.isEmpty() || chest.isEmpty() || waist.isEmpty() || hip.isEmpty()) {
            showError("Please fill in all measurement fields.");
            return;
        }

        try {
            Double.parseDouble(weight);
            Double.parseDouble(chest);
            Double.parseDouble(waist);
            Double.parseDouble(hip);
        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values.");
            return;
        }

        Date selectedDate = (Date) dateSpinner.getValue();
        String dateStr = new SimpleDateFormat("dd/MM/yyyy").format(selectedDate);
        tableModel.addRow(new Object[]{dateStr, weight, chest, waist, hip});
        saveEntryToFile(dateStr, weight, chest, waist, hip);
        updateSummary();
        clearFields(dateSpinner);
    }

    private void clearFields(JSpinner dateSpinner) {
        weightField.setText("");
        chestField.setText("");
        waistField.setText("");
        hipField.setText("");
        dateSpinner.setValue(new Date());
    }

    private void saveEntryToFile(String dateStr, String weight, String chest, String waist, String hip) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFile, true))) {
            writer.write("Date: " + dateStr + "\n");
            writer.write("Weight (kg): " + weight + "\n");
            writer.write("Chest (cm): " + chest + "\n");
            writer.write("Waist (cm): " + waist + "\n");
            writer.write("Hip (cm): " + hip + "\n");
            writer.write("\n");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void loadEntriesFromFile() {
        tableModel.setRowCount(0);
        List<String[]> entries = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            String date = "";
            String weight = "";
            String chest = "";
            String waist = "";
            String hip = "";

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Date:")) {
                    date = normalizeDateString(line.substring(line.indexOf(':') + 1).trim());
                } else if (line.startsWith("Weight")) {
                    weight = line.substring(line.indexOf(':') + 1).trim();
                } else if (line.startsWith("Chest")) {
                    chest = line.substring(line.indexOf(':') + 1).trim();
                } else if (line.startsWith("Waist")) {
                    waist = line.substring(line.indexOf(':') + 1).trim();
                } else if (line.startsWith("Hip")) {
                    hip = line.substring(line.indexOf(':') + 1).trim();
                } else if (line.trim().isEmpty()) {
                    if (!date.isEmpty() && !weight.isEmpty() && !chest.isEmpty() && !waist.isEmpty() && !hip.isEmpty()) {
                        entries.add(new String[]{date, weight, chest, waist, hip});
                    }
                    date = weight = chest = waist = hip = "";
                }
            }

            if (!date.isEmpty() && !weight.isEmpty() && !chest.isEmpty() && !waist.isEmpty() && !hip.isEmpty()) {
                entries.add(new String[]{date, weight, chest, waist, hip});
            }
        } catch (IOException e) {
            summaryArea.setText("No progress entries yet.");
            return;
        }

        for (String[] entry : entries) {
            tableModel.addRow(entry);
        }
        updateSummary();
    }

    private String normalizeDateString(String dateText) {
        String[] patterns = {"dd/MM/yyyy", "EEE MMM dd HH:mm:ss zzz yyyy", "EEE MMM dd HH:mm:ss z yyyy"};
        for (String pattern : patterns) {
            try {
                return new SimpleDateFormat(pattern).parse(dateText).toString();
            } catch (ParseException ignored) {
            }
        }
        return dateText;
    }

    private void updateSummary() {
        int rowCount = tableModel.getRowCount();
        if (rowCount == 0) {
            summaryArea.setText("No progress entries yet.");
            return;
        }

        String latestDate = (String) tableModel.getValueAt(rowCount - 1, 0);
        String latestWeight = (String) tableModel.getValueAt(rowCount - 1, 1);
        String firstWeight = (String) tableModel.getValueAt(0, 1);

        double latest = Double.parseDouble(latestWeight);
        double initial = Double.parseDouble(firstWeight);
        double change = latest - initial;

        summaryArea.setText("Latest entry: " + latestDate + "\n"
                + "Latest weight: " + latestWeight + " kg\n"
                + "Weight change since first entry: " + String.format("%.2f", change) + " kg");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(progressTracking::new);
    }
}
