package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskAnalyticsTest {

    private final TaskAnalytics analytics = new TaskAnalytics();

    @Test
    void countsTasksByStatus() {
        List<Task> tasks = List.of(
                task("T-103", "backend", 3, TaskStatus.READY),
                task("T-101", "frontend", 5, TaskStatus.DONE),
                task("T-102", "backend", 2, TaskStatus.READY));

        Map<TaskStatus, Integer> counts = analytics.countByStatus(tasks);

        assertEquals(Map.of(
                TaskStatus.READY, 2,
                TaskStatus.DONE, 1), counts);
    }

    @Test
    void countsEmptyList() {
        assertTrue(analytics.countByStatus(List.of()).isEmpty());
        assertTrue(analytics.uniqueCategories(List.of()).isEmpty());
        assertTrue(analytics.sortedByHoursAndId(List.of()).isEmpty());
    }

    @Test
    void returnsUniqueCategories() {
        List<Task> tasks = List.of(
                task("T-101", "backend", 3, TaskStatus.READY),
                task("T-102", "frontend", 5, TaskStatus.READY),
                task("T-103", "backend", 2, TaskStatus.DONE));

        Set<String> categories = analytics.uniqueCategories(tasks);

        assertEquals(Set.of("backend", "frontend"), categories);
        assertEquals(2, categories.size());
    }

    @Test
    void sortsByHoursThenIdWithoutChangingInput() {
        List<Task> tasks = new ArrayList<>(List.of(
                task("T-104", "backend", 5, TaskStatus.READY),
                task("T-102", "frontend", 3, TaskStatus.DONE),
                task("T-101", "backend", 3, TaskStatus.READY),
                task("T-103", "backend", 2, TaskStatus.IN_PROGRESS)));
        List<String> originalIds = ids(tasks);

        List<Task> sorted = analytics.sortedByHoursAndId(tasks);

        assertEquals(List.of("T-103", "T-101", "T-102", "T-104"), ids(sorted));
        assertEquals(originalIds, ids(tasks));
    }

    @Test
    void handlesSingleTask() {
        Task task = task("T-201", "backend", 8, TaskStatus.BLOCKED);

        assertEquals(Map.of(TaskStatus.BLOCKED, 1), analytics.countByStatus(List.of(task)));
        assertEquals(Set.of("backend"), analytics.uniqueCategories(List.of(task)));
        assertEquals(List.of(task), analytics.sortedByHoursAndId(List.of(task)));
    }

    private Task task(String id, String category, int hours, TaskStatus status) {
        return new Task(id, "Task " + id, category, hours, status);
    }

    private List<String> ids(List<Task> tasks) {
        List<String> result = new ArrayList<>();
        for (Task task : tasks) {
            result.add(task.getId());
        }
        return result;
    }
}
