import java.util.ArrayList;
import java.util.List;

public class Calories {
    private int calories;
    private final List<Exercise> exercises;

    public Calories() {
        this.exercises = new ArrayList<>();
    }

    public void addExercise(Exercise exercise) {
        exercises.add(exercise);
        calories += exercise.getCalories();
    }

    public int getTotalCalories() {
        return calories;
    }

    public List<Exercise> getExercises() {
        return exercises;
    }
}
