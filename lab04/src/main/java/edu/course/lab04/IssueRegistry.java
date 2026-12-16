package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Хранилище задач проекта по их идентификаторам.
 *
 * <p>Реализовано через композицию с {@link HashMap}: сам registry не является
 * наследником коллекции и предоставляет только необходимые операции.</p>
 */
public final class IssueRegistry {

    private final Map<IssueId, ProjectTask> tasks = new HashMap<>();

    /**
     * Добавляет задачу или заменяет уже сохраненную задачу с тем же ключом.
     *
     * @param id   идентификатор задачи
     * @param task задача
     * @throws NullPointerException если ключ или значение равны {@code null}
     */
    public void put(IssueId id, ProjectTask task) {
        tasks.put(Objects.requireNonNull(id, "id"), Objects.requireNonNull(task, "task"));
    }

    /**
     * Возвращает задачу по идентификатору или {@code null}, если ключа нет.
     */
    public ProjectTask get(IssueId id) {
        return tasks.get(id);
    }

    /**
     * Удаляет задачу по идентификатору.
     *
     * @return удаленная задача или {@code null}, если ключа не было
     */
    public ProjectTask remove(IssueId id) {
        return tasks.remove(id);
    }

    public boolean contains(IssueId id) {
        return tasks.containsKey(id);
    }

    public int size() {
        return tasks.size();
    }

    public boolean isEmpty() {
        return tasks.isEmpty();
    }
}
