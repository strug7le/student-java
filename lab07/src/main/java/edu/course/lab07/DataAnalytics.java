package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Аналитика задач через последовательные Stream API конвейеры.
 * Входные списки не изменяются.
 */
public final class DataAnalytics {

    /**
     * Отбирает задачи с указанным статусом.
     */
    public List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        Objects.requireNonNull(tasks, "tasks");
        Objects.requireNonNull(status, "status");
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    /**
     * Возвращает отсортированный список нормализованных (без пробелов по краям)
     * уникальных категорий.
     */
    public List<String> sortedCategories(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        return tasks.stream()
                .map(Task::getCategory)
                .map(String::trim)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Считает число задач по категориям.
     */
    public Map<String, Long> countByCategory(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        return tasks.stream()
                .collect(Collectors.groupingBy(Task::getCategory, Collectors.counting()));
    }

    /**
     * Находит задачу с максимальной оценкой трудоемкости.
     */
    public Optional<Task> maxByHours(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        return tasks.stream()
                .max(Comparator.comparingInt(Task::getEstimatedHours));
    }

    /**
     * Возвращает новый список задач, отсортированный по трудоемкости и идентификатору.
     */
    public List<Task> sortedByHoursAndId(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        return tasks.stream()
                .sorted(Comparator.comparingInt(Task::getEstimatedHours)
                        .thenComparing(Task::getId))
                .toList();
    }
}
