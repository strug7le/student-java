package edu.course.lab04;

/**
 * Минимальная модель задачи проекта, используемая как значение в registry.
 */
public final class ProjectTask {

    private final String id;
    private final String title;
    private final int estimatedHours;

    /**
     * Создает задачу проекта.
     *
     * @param id             идентификатор задачи
     * @param title          название задачи
     * @param estimatedHours оценка трудоемкости в часах
     * @throws IllegalArgumentException если текстовые поля пусты или оценка неположительна
     */
    public ProjectTask(String id, String title, int estimatedHours) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        if (estimatedHours <= 0) {
            throw new IllegalArgumentException("estimated hours must be positive");
        }
        this.estimatedHours = estimatedHours;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    @Override
    public String toString() {
        return "ProjectTask{id='" + id + "', title='" + title
                + "', estimatedHours=" + estimatedHours + "}";
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value;
    }
}
