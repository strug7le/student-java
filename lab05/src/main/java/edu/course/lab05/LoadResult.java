package edu.course.lab05;

import java.util.List;

/**
 * Результат загрузки файла: корректные объекты и ошибки отдельных строк.
 */
public final class LoadResult {

    private final List<Task> tasks;
    private final List<ValidationError> errors;

    /**
     * Создает результат загрузки с защитными копиями списков.
     *
     * @param tasks  корректно разобранные задачи
     * @param errors ошибки валидации строк
     */
    public LoadResult(List<Task> tasks, List<ValidationError> errors) {
        this.tasks = List.copyOf(tasks);
        this.errors = List.copyOf(errors);
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
