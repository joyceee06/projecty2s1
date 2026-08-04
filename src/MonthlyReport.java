import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MonthlyReport extends JFrame {
    private final JButton generateButton;
    private final JPanel mainPanel;
    private final JTextArea reportArea;
    private final JComboBox<String> monthComboBox;

    public MonthlyReport() {
        setTitle("Monthly Report");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(new Color(12, 20, 45));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(new Color(12, 20, 45));

        JLabel titleLabel = new JLabel("Generated Monthly Report", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
        monthComboBox = new JComboBox<>(months);
        monthComboBox.setFont(new Font("SansSerif", Font.PLAIN, 16));
        monthComboBox.setBackground(new Color(240, 248, 255));
        monthComboBox.setSelectedIndex(1);

        JPanel comboPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        comboPanel.setBackground(new Color(12, 20, 45));
        comboPanel.add(monthComboBox);
        headerPanel.add(comboPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        generateButton = new JButton("Generate Report");
        generateButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        generateButton.setBackground(new Color(85, 105, 255));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFocusPainted(false);
        generateButton.setBorderPainted(false);
        generateButton.setOpaque(true);
        generateButton.setContentAreaFilled(true);
        generateButton.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        generateButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                generateButton.setBackground(new Color(65, 85, 235));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                generateButton.setBackground(new Color(85, 105, 255));
            }
        });

        generateButton.addActionListener(e -> generateMonthlyReport());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(12, 20, 45));
        buttonPanel.add(generateButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        reportArea.setBackground(new Color(245, 247, 255));
        reportArea.setForeground(new Color(35, 45, 70));
        reportArea.setLineWrap(true);
        reportArea.setWrapStyleWord(true);
        reportArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 105, 255), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    public void generateMonthlyReport() {
        StringBuilder reportContent = new StringBuilder();
        String selectedMonth = (String) monthComboBox.getSelectedItem();

        reportContent.append("Monthly summary for ").append(selectedMonth).append(":\n\n");

        List<String> workoutEntries = readWorkoutEntries(selectedMonth);
        List<String> foodEntries = readFoodEntries(selectedMonth);
        List<String> progressEntries = readProgressEntries(selectedMonth);

        appendSection(reportContent, "Workouts", workoutEntries);
        appendSection(reportContent, "Food Tracking", foodEntries);
        appendSection(reportContent, "Progress Tracking", progressEntries);

        if (workoutEntries.isEmpty() && foodEntries.isEmpty() && progressEntries.isEmpty()) {
            reportContent.append("No records found for the selected month.\n");
        }

        reportArea.setText(reportContent.toString());
    }

    private void appendSection(StringBuilder reportContent, String title, List<String> entries) {
        reportContent.append(title).append(":\n");
        if (entries.isEmpty()) {
            reportContent.append("  - None\n");
        } else {
            for (String entry : entries) {
                reportContent.append("  - ").append(entry).append("\n");
            }
        }
        reportContent.append("\n");
    }

    private List<String> readWorkoutEntries(String selectedMonth) {
        List<String> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("workout_data.txt"))) {
            String line;
            Date currentDate = null;
            StringBuilder workoutDetails = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Date: ")) {
                    if (currentDate != null && workoutDetails.length() > 0) {
                        addIfMatchesMonth(entries, currentDate, selectedMonth, workoutDetails.toString().trim());
                    }
                    currentDate = parseDate(line.substring(6).trim());
                    workoutDetails = new StringBuilder();
                } else if (!line.trim().isEmpty()) {
                    workoutDetails.append(line.trim()).append(" | ");
                }
            }

            if (currentDate != null && workoutDetails.length() > 0) {
                addIfMatchesMonth(entries, currentDate, selectedMonth, workoutDetails.toString().trim());
            }
        } catch (IOException e) {
            // Ignore missing file and show no entries.
        }
        return entries;
    }

    private List<String> readFoodEntries(String selectedMonth) {
        List<String> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("food_data.txt"))) {
            String line;
            Date currentDate = null;
            String food = "";
            String quantity = "";
            String calories = "";

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Date: ")) {
                    if (currentDate != null && !food.isEmpty()) {
                        addFoodEntry(entries, currentDate, selectedMonth, food, quantity, calories);
                    }
                    currentDate = parseDate(line.substring(6).trim());
                    food = "";
                    quantity = "";
                    calories = "";
                } else if (line.startsWith("Food: ")) {
                    food = line.substring(6).trim();
                } else if (line.startsWith("Quantity: ")) {
                    quantity = line.substring(10).trim();
                } else if (line.startsWith("Total Calories: ")) {
                    calories = line.substring(16).trim();
                }
            }

            if (currentDate != null && !food.isEmpty()) {
                addFoodEntry(entries, currentDate, selectedMonth, food, quantity, calories);
            }
        } catch (IOException e) {
            // Ignore missing file and show no entries.
        }
        return entries;
    }

    private List<String> readProgressEntries(String selectedMonth) {
        List<String> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("progress_data.txt"))) {
            String line;
            Date currentDate = null;
            String weight = "";
            String chest = "";
            String waist = "";
            String hip = "";

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Date: ")) {
                    if (currentDate != null && !weight.isEmpty()) {
                        addProgressEntry(entries, currentDate, selectedMonth, weight, chest, waist, hip);
                    }
                    currentDate = parseDate(line.substring(6).trim());
                    weight = "";
                    chest = "";
                    waist = "";
                    hip = "";
                } else if (line.startsWith("Weight (kg): ")) {
                    weight = line.substring(14).trim();
                } else if (line.startsWith("Chest (cm): ")) {
                    chest = line.substring(13).trim();
                } else if (line.startsWith("Waist (cm): ")) {
                    waist = line.substring(13).trim();
                } else if (line.startsWith("Hip (cm): ")) {
                    hip = line.substring(11).trim();
                }
            }

            if (currentDate != null && !weight.isEmpty()) {
                addProgressEntry(entries, currentDate, selectedMonth, weight, chest, waist, hip);
            }
        } catch (IOException e) {
            // Ignore missing file and show no entries.
        }
        return entries;
    }

    private void addIfMatchesMonth(List<String> entries, Date date, String selectedMonth, String details) {
        if (date != null && matchesMonth(date, selectedMonth)) {
            entries.add(formatDate(date) + " - " + details);
        }
    }

    private void addFoodEntry(List<String> entries, Date date, String selectedMonth, String food, String quantity, String calories) {
        if (date != null && matchesMonth(date, selectedMonth)) {
            entries.add(formatDate(date) + " - " + food + " (" + quantity + ", " + calories + ")");
        }
    }

    private void addProgressEntry(List<String> entries, Date date, String selectedMonth, String weight, String chest, String waist, String hip) {
        if (date != null && matchesMonth(date, selectedMonth)) {
            entries.add(formatDate(date) + " - Weight " + weight + " kg | Chest " + chest + " cm | Waist " + waist + " cm | Hip " + hip + " cm");
        }
    }

    private boolean matchesMonth(Date date, String selectedMonth) {
        if (date == null) {
            return false;
        }
        return new SimpleDateFormat("MMMM", Locale.ENGLISH).format(date).equals(selectedMonth);
    }

    private String formatDate(Date date) {
        return new SimpleDateFormat("d MMMM yyyy (EEEE)", Locale.ENGLISH).format(date);
    }

    private Date parseDate(String dateText) {
        String[] patterns = {"dd/MM/yyyy", "EEE MMM dd HH:mm:ss zzz yyyy", "EEE MMM dd HH:mm:ss z yyyy"};
        for (String pattern : patterns) {
            try {
                return new SimpleDateFormat(pattern, Locale.ENGLISH).parse(dateText);
            } catch (ParseException ignored) {
            }
        }
        return null;
    }

    public static void main(String[] args) {
        new MonthlyReport();
    }
}