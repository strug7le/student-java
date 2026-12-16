package edu.course.lab05;

import java.util.Objects;

/**
 * Описывает ошибку одной строки входного файла.
 */
public final class ValidationError {

    private final int lineNumber;
    private final String field;
    private final String message;

    /**
     * Создает описание ошибки записи.
     *
     * @param lineNumber номер строки в файле, начиная с 1
     * @param field      имя поля или {@code row} для ошибки структуры строки
     * @param message    понятное описание ошибки
     */
    public ValidationError(int lineNumber, String field, String message) {
        if (lineNumber <= 0) {
            throw new IllegalArgumentException("lineNumber must be positive");
        }
        this.lineNumber = lineNumber;
        this.field = Objects.requireNonNull(field, "field");
        this.message = Objects.requireNonNull(message, "message");
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ValidationError)) {
            return false;
        }
        ValidationError that = (ValidationError) other;
        return lineNumber == that.lineNumber
                && field.equals(that.field)
                && message.equals(that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lineNumber, field, message);
    }

    @Override
    public String toString() {
        return "ValidationError{lineNumber=" + lineNumber
                + ", field='" + field + '\''
                + ", message='" + message + '\'' + '}';
    }
}
