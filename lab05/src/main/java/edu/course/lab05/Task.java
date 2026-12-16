package edu.course.lab05;

import java.util.Objects;

/**
 * Профильная модель задачи программного проекта.
 */
public final class Task {

    private final String id;
    private final String title;
    private final String category;
    private final int estimatedHours;
    private final TaskStatus status;

    /**
     * Создает задачу с проверкой предметных ограничений.
     *
     * @param id             идентификатор задачи
     * @param title          название задачи
     * @param category       категория задачи
     * @param estimatedHours оценка трудоемкости в часах
     * @param status         статус задачи
     * @throws IllegalArgumentException если текстовые поля пусты или оценка неположительна
     */
    public Task(String id, String title, String category, int estimatedHours, TaskStatus status) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        this.category = requireText(category, "category");
        if (estimatedHours <= 0) {
            throw new IllegalArgumentException("estimatedHours must be positive");
        }
        this.estimatedHours = estimatedHours;
        this.status = Objects.requireNonNull(status, "status");
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public TaskStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Task{id='" + id + "', title='" + title + "', category='" + category
                + "', estimatedHours=" + estimatedHours + ", status=" + status + '}';
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value;
    }
}
