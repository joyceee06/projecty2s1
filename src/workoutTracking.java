import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class workoutTracking extends JFrame {
    private final Workout workout;
    private final Calories calories;
    private final JSplitPane splitPane;
    private final JPanel inputPanel;
    private final JPanel formPanel;
    private final JLabel titleLabel;
    private final JTextField nameField;
    private final JTextField durationField;
    private final JTextField caloriesField;
    private final JComboBox<String> categoryComboBox;
    private final JSpinner dateSpinner;
    private final JButton addButton;
    private final JTextArea displayArea;
    private final JScrollPane scrollPane;

    public workoutTracking() {
        setTitle("Workout Tracker");
        setSize(850, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        workout = new Workout(new Date());
        calories = new Calories();

        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(320);
        splitPane.setDividerSize(6);
        splitPane.setBorder(BorderFactory.createEmptyBorder());

        displayArea = new JTextArea();
        displayArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        displayArea.setEditable(false);
        displayArea.setBackground(new Color(245, 247, 255));
        displayArea.setForeground(new Color(40, 40, 60));
        displayArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(85, 105, 255), 1), "Workout Summary"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        scrollPane = new JScrollPane(displayArea);
        scrollPane.setPreferredSize(new Dimension(300, 0));

        inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        inputPanel.setBackground(new Color(24, 34, 67));

        titleLabel = new JLabel("Workout Tracker", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        inputPanel.add(titleLabel, BorderLayout.NORTH);

        formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBackground(new Color(24, 34, 67));
        formPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        formPanel.add(createLabel("Date:"));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy"));
        dateSpinner.setValue(new Date());
        formPanel.add(dateSpinner);

        formPanel.add(createLabel("Workout Name:"));
        nameField = new JTextField(10);
        formPanel.add(nameField);

        formPanel.add(createLabel("Category:"));
        categoryComboBox = new JComboBox<>(new String[]{"Aerobic", "Anaerobic", "Strength Training"});
        categoryComboBox.setBackground(new Color(255, 255, 255));
        categoryComboBox.setFont(new Font("Berlin Sans FB", Font.PLAIN, 14));
        formPanel.add(categoryComboBox);

        formPanel.add(createLabel("Duration (min):"));
        durationField = new JTextField(5);
        formPanel.add(durationField);

        formPanel.add(createLabel("Calories Burned (kCal):"));
        caloriesField = new JTextField(5);
        formPanel.add(caloriesField);

        addButton = new JButton("Record Exercise");
        addButton.setBackground(new Color(85, 105, 255));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        addButton.setOpaque(true);
        addButton.setContentAreaFilled(true);
        addButton.setBorderPainted(false);
        addButton.setFocusPainted(false);
        addButton.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        addButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                addButton.setBackground(new Color(65, 85, 235));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                addButton.setBackground(new Color(85, 105, 255));
            }
        });

        addButton.addActionListener(e -> handleAddExercise());

        inputPanel.add(formPanel, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.SOUTH);

        splitPane.setLeftComponent(scrollPane);
        splitPane.setRightComponent(inputPanel);

        loadPreviousWorkouts();

        getContentPane().add(splitPane);
        setVisible(true);
    }

    private void handleAddExercise() {
        String name = nameField.getText().trim();
        String categoryName = (String) categoryComboBox.getSelectedItem();

        if (name.isEmpty()) {
            showError("Please enter a workout name.");
            return;
        }

        try {
            int duration = Integer.parseInt(durationField.getText().trim());
            int cal = Integer.parseInt(caloriesField.getText().trim());

            if (duration < 0 || cal < 0) {
                showError("Duration and calories must be non-negative.");
                return;
            }

            Date selectedDate = (Date) dateSpinner.getValue();
            Exercise exercise = new Exercise(name, duration, cal, new Category(categoryName, ""), selectedDate);
            workout.addExercise(exercise);
            calories.addExercise(exercise);

            saveWorkoutDataToFile(exercise);
            displayWorkoutSummary();
            clearFields();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers for duration and calories.");
        }
    }

    private void clearFields() {
        nameField.setText("");
        durationField.setText("");
        caloriesField.setText("");
        dateSpinner.setValue(new Date());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.WARNING_MESSAGE);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(230, 235, 255));
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return label;
    }

    private void displayWorkoutSummary() {
        StringBuilder summary = new StringBuilder();
        for (Exercise e : workout.getExercises()) {
            summary.append("Workout: ").append(e.getName())
                   .append("\nCategory: ").append(e.getCategory().getName())
                   .append("\nDuration: ").append(e.getDuration())
                   .append(" mins\nCalories: ").append(e.getCalories())
                   .append(" kCal\nDate: ").append(e.getDate())
                   .append("\n\n");
        }
        summary.append("\nTotal Duration: ").append(workout.getTotalDuration()).append(" mins");
        summary.append("\nTotal Calories: ").append(calories.getTotalCalories()).append(" kCal");
        displayArea.setText(summary.toString());
    }

    private void loadPreviousWorkouts() {
        try (BufferedReader reader = new BufferedReader(new FileReader("workout_data.txt"))) {
            String line;
            String name = "";
            String category = "";
            int duration = 0;
            int calorie = 0;
            Date date = null;
            List<Exercise> loadedExercises = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Date: ")) {
                    String dateText = line.substring(6).trim();
                    date = parseStoredDate(dateText);
                } else if (line.startsWith("Workout: ")) {
                    name = line.substring(9).trim();
                } else if (line.startsWith("Category: ")) {
                    category = line.substring(10).trim();
                } else if (line.startsWith("Duration: ")) {
                    String durationText = line.substring(10).trim();
                    duration = Integer.parseInt(durationText.replace(" mins", ""));
                } else if (line.startsWith("Calories: ")) {
                    String calorieText = line.substring(10).trim();
                    calorie = Integer.parseInt(calorieText.replace(" kCal", ""));
                } else if (line.trim().isEmpty()) {
                    if (date != null && !name.isEmpty()) {
                        loadedExercises.add(new Exercise(name, duration, calorie, new Category(category, ""), date));
                    }
                    name = "";
                    category = "";
                    duration = 0;
                    calorie = 0;
                    date = null;
                }
            }

            if (date != null && !name.isEmpty()) {
                loadedExercises.add(new Exercise(name, duration, calorie, new Category(category, ""), date));
            }

            for (Exercise exercise : loadedExercises) {
                workout.addExercise(exercise);
                calories.addExercise(exercise);
            }
            displayWorkoutSummary();
        } catch (IOException e) {
            displayArea.setText("No previous workouts found.");
        }
    }

    private Date parseStoredDate(String dateText) {
        try {
            return new java.text.SimpleDateFormat("dd/MM/yyyy").parse(dateText);
        } catch (java.text.ParseException e) {
            try {
                return new java.text.SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy").parse(dateText);
            } catch (java.text.ParseException ex) {
                return new Date();
            }
        }
    }

    private void saveWorkoutDataToFile(Exercise exercise) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("workout_data.txt", true))) {
            writer.write("Date: " + exercise.getDate() + "\n");
            writer.write("Workout: " + exercise.getName() + "\n");
            writer.write("Category: " + exercise.getCategory().getName() + "\n");
            writer.write("Duration: " + exercise.getDuration() + " mins\n");
            writer.write("Calories: " + exercise.getCalories() + " kCal\n");
            writer.write("\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
