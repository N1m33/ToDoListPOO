import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task {
    private int id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private boolean isCompleted;
    private Priority priority;
    private String category;

    public enum Priority {
        HIGH, MEDIUM, LOW
    }

    public Task(int id, String title, String description, LocalDate dueDate, Priority priority, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.isCompleted = false;
        this.priority = priority;
        this.category = category;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isCompleted() { return isCompleted; }
    public Priority getPriority() { return priority; }
    public String getCategory() { return category; }

    // Setters
    public void setCompleted(boolean completed) { isCompleted = completed; }
    
    // Método para mostrar la fecha bonita en la tabla
    public String getFormattedDate() {
        if (dueDate == null) return "Sin fecha";
        return dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    // Método para obtener estado en texto
    public String getStatusString() {
        return isCompleted ? "Completada" : "Pendiente";
    }
}