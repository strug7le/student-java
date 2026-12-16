package edu.course.lab06;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Аналитика задач обычными коллекциями и циклами.
 */
public final class TaskAnalytics {

    /**
     * Считает число задач для каждого статуса.
     */
    public Map<TaskStatus, Integer> countByStatus(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        Map<TaskStatus, Integer> counts = new EnumMap<>(TaskStatus.class);
        for (Task task : tasks) {
            Objects.requireNonNull(task, "task");
            TaskStatus status = task.getStatus();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return Collections.unmodifiableMap(counts);
    }

    /**
     * Возвращает уникальные категории в порядке первого появления.
     */
    public Set<String> uniqueCategories(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        Set<String> categories = new LinkedHashSet<>();
        for (Task task : tasks) {
            Objects.requireNonNull(task, "task");
            categories.add(task.getCategory());
        }
        return Collections.unmodifiableSet(categories);
    }

    /**
     * Возвращает новый список задач, отсортированный по трудоемкости и идентификатору.
     * Исходный список не изменяется.
     */
    public List<Task> sortedByHoursAndId(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks");
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.comparingInt(Task::getEstimatedHours)
                .thenComparing(Task::getId));
        return List.copyOf(sorted);
    }
}
