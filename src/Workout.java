import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Workout implements Serializable {
    private final Date date;
    private final List<Exercise> exercises;

    public Workout(Date date) {
        this.date = date;
        this.exercises = new ArrayList<>();
    }

    public Date getDate() {
        return date;
    }

    public void addExercise(Exercise exercise) {
        exercises.add(exercise);
    }

    public List<Exercise> getExercises() {
        return exercises;
    }

    public int getTotalDuration() {
        int totalDuration = 0;
        for (Exercise e : exercises) {
            totalDuration += e.getDuration();
        }
        return totalDuration;
    }

    public int getTotalCalories() {
        int totalCalories = 0;
        for (Exercise e : exercises) {
            totalCalories += e.getCalories();
        }
        return totalCalories;
    }
}
