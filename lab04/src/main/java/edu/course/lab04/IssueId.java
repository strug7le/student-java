package edu.course.lab04;

import java.util.Objects;

/**
 * Неизменяемый идентификатор задачи проекта.
 *
 * <p>Логическое равенство и хеш-код определяются одной парой полей:
 * {@code projectCode} и {@code number}. Класс объявлен {@code final},
 * а все поля неизменяемы, поэтому объект безопасно использовать в качестве
 * ключа {@code HashMap}.</p>
 */
public final class IssueId {

    private final String projectCode;
    private final int number;

    /**
     * Создает идентификатор задачи.
     *
     * @param projectCode код проекта
     * @param number      номер задачи в проекте, должен быть положительным
     * @throws IllegalArgumentException если код проекта пуст или номер неположителен
     */
    public IssueId(String projectCode, int number) {
        if (projectCode == null || projectCode.isBlank()) {
            throw new IllegalArgumentException("project code must not be null or blank");
        }
        if (number <= 0) {
            throw new IllegalArgumentException("issue number must be positive");
        }
        this.projectCode = projectCode;
        this.number = number;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public int getNumber() {
        return number;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof IssueId issueId)) {
            return false;
        }
        return number == issueId.number
                && projectCode.equals(issueId.projectCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectCode, number);
    }

    @Override
    public String toString() {
        return projectCode + "-" + number;
    }
}
