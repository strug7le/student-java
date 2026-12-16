package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void handlesEmptyList() {
        List<Task> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, TaskStatus.READY).isEmpty());
        assertTrue(analytics.sortedCategories(empty).isEmpty());
        assertTrue(analytics.countByCategory(empty).isEmpty());
        assertEquals(Optional.empty(), analytics.maxByHours(empty));
        assertTrue(analytics.sortedByHoursAndId(empty).isEmpty());
    }

    @Test
    void handlesSingleTask() {
        Task task = task("T-101", "backend", 8, TaskStatus.READY);

        assertEquals(List.of(task), analytics.filterByStatus(List.of(task), TaskStatus.READY));
        assertEquals(List.of("backend"), analytics.sortedCategories(List.of(task)));
        assertEquals(Map.of("backend", 1L), analytics.countByCategory(List.of(task)));
        assertEquals(Optional.of(task), analytics.maxByHours(List.of(task)));
        assertEquals(List.of(task), analytics.sortedByHoursAndId(List.of(task)));
    }

    @Test
    void filtersByStatusAndGroupsByCategory() {
        List<Task> tasks = List.of(
                task("T-101", "backend", 8, TaskStatus.READY),
                task("T-102", "frontend", 3, TaskStatus.DONE),
                task("T-103", "backend", 5, TaskStatus.READY),
                task("T-104", "backend", 2, TaskStatus.DONE));

        assertEquals(List.of("T-101", "T-103"), ids(analytics.filterByStatus(tasks, TaskStatus.READY)));
        assertTrue(analytics.filterByStatus(tasks, TaskStatus.BLOCKED).isEmpty());

        assertEquals(Map.of("backend", 3L, "frontend", 1L), analytics.countByCategory(tasks));
        assertEquals(List.of("backend", "frontend"), analytics.sortedCategories(tasks));
    }

    @Test
    void sortsByHoursThenIdForEqualPrimaryKeys() {
        List<Task> tasks = List.of(
                task("T-104", "backend", 5, TaskStatus.READY),
                task("T-102", "backend", 3, TaskStatus.READY),
                task("T-101", "backend", 3, TaskStatus.READY));

        assertEquals(List.of("T-101", "T-102", "T-104"), ids(analytics.sortedByHoursAndId(tasks)));
    }

    @Test
    void returnsMaxTaskWhenPresent() {
        Task small = task("T-101", "backend", 3, TaskStatus.READY);
        Task large = task("T-102", "frontend", 8, TaskStatus.IN_PROGRESS);

        assertEquals(Optional.of(large), analytics.maxByHours(List.of(small, large)));
    }

    @Test
    void doesNotChangeInputList() {
        List<Task> input = new ArrayList<>(List.of(
                task("T-102", "frontend", 8, TaskStatus.READY),
                task("T-101", " backend ", 3, TaskStatus.DONE)));
        List<String> originalIds = ids(input);

        analytics.filterByStatus(input, TaskStatus.READY);
        analytics.sortedCategories(input);
        analytics.countByCategory(input);
        analytics.maxByHours(input);
        analytics.sortedByHoursAndId(input);

        assertEquals(originalIds, ids(input));
        assertEquals("T-102", input.get(0).getId());
        assertEquals("T-101", input.get(1).getId());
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
