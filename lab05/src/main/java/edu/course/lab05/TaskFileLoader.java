package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Загружает задачи из текстового файла в формате UTF-8 с разделителем {@code ;}.
 *
 * <p>Ошибки чтения файла и заголовка приводят к {@link DataLoadingException}.
 * Ошибки отдельных строк собираются в {@link LoadResult} и не прерывают загрузку
 * остальных записей.</p>
 */
public final class TaskFileLoader {

    public static final String HEADER = "id;title;category;estimatedHours;status";
    private static final int FIELD_COUNT = 5;

    /**
     * Читает и разбирает файл задач.
     *
     * @param path путь к файлу в кодировке UTF-8
     * @return корректные задачи и список ошибок строк
     * @throws DataLoadingException если файл недоступен или заголовок неверен
     */
    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException cause) {
            throw new DataLoadingException("Cannot read " + path, cause);
        }

        if (lines.isEmpty()) {
            throw new DataLoadingException("Cannot read header from " + path);
        }

        String header = stripBom(lines.get(0)).trim();
        if (!HEADER.equals(header)) {
            throw new DataLoadingException(
                    "Invalid header in " + path + ": expected '" + HEADER + "'");
        }

        List<Task> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        for (int index = 1; index < lines.size(); index++) {
            int lineNumber = index + 1;
            String line = lines.get(index);
            if (line.isBlank()) {
                continue;
            }

            List<String> fields;
            try {
                fields = splitFields(line);
            } catch (IllegalArgumentException cause) {
                errors.add(new ValidationError(lineNumber, "row", cause.getMessage()));
                continue;
            }

            if (fields.size() != FIELD_COUNT) {
                errors.add(new ValidationError(lineNumber, "row",
                        "expected " + FIELD_COUNT + " fields but got " + fields.size()));
                continue;
            }

            parseRecord(lineNumber, fields, tasks, errors);
        }

        return new LoadResult(tasks, errors);
    }

    private void parseRecord(int lineNumber, List<String> fields,
                             List<Task> tasks, List<ValidationError> errors) {
        String id = fields.get(0);
        String title = fields.get(1);
        String category = fields.get(2);
        String hoursText = fields.get(3);
        String statusText = fields.get(4);

        List<ValidationError> rowErrors = new ArrayList<>();

        if (id.isBlank()) {
            rowErrors.add(new ValidationError(lineNumber, "id", "must not be blank"));
        }
        if (title.isBlank()) {
            rowErrors.add(new ValidationError(lineNumber, "title", "must not be blank"));
        }
        if (category.isBlank()) {
            rowErrors.add(new ValidationError(lineNumber, "category", "must not be blank"));
        }

        int estimatedHours = 0;
        if (hoursText.isBlank()) {
            rowErrors.add(new ValidationError(lineNumber, "estimatedHours", "must not be blank"));
        } else {
            try {
                estimatedHours = Integer.parseInt(hoursText);
                if (estimatedHours <= 0) {
                    rowErrors.add(new ValidationError(lineNumber, "estimatedHours",
                            "must be positive"));
                }
            } catch (NumberFormatException cause) {
                rowErrors.add(new ValidationError(lineNumber, "estimatedHours",
                        "must be an integer: " + hoursText));
            }
        }

        TaskStatus status = null;
        if (statusText.isBlank()) {
            rowErrors.add(new ValidationError(lineNumber, "status", "must not be blank"));
        } else {
            try {
                status = TaskStatus.valueOf(statusText);
            } catch (IllegalArgumentException cause) {
                rowErrors.add(new ValidationError(lineNumber, "status",
                        "unknown status: " + statusText));
            }
        }

        if (!rowErrors.isEmpty()) {
            errors.addAll(rowErrors);
            return;
        }

        tasks.add(new Task(id, title, category, estimatedHours, status));
    }

    /**
     * Разбирает строку на поля вручную, поддерживая поля в двойных кавычках
     * и разделитель внутри них.
     */
    private List<String> splitFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean quoted = false;
        boolean closedQuote = false;

        for (int index = 0; index < line.length(); index++) {
            char current = line.charAt(index);

            if (inQuotes) {
                if (current == '"') {
                    if (index + 1 < line.length() && line.charAt(index + 1) == '"') {
                        field.append('"');
                        index++;
                    } else {
                        inQuotes = false;
                        closedQuote = true;
                    }
                } else {
                    field.append(current);
                }
            } else if (current == ';') {
                fields.add(finishField(field, quoted));
                field.setLength(0);
                quoted = false;
                closedQuote = false;
            } else if (!closedQuote && current == '"') {
                if (isBlank(field)) {
                    field.setLength(0);
                    inQuotes = true;
                    quoted = true;
                } else {
                    throw new IllegalArgumentException(
                            "unexpected quote at position " + (index + 1));
                }
            } else {
                if (closedQuote && !Character.isWhitespace(current)) {
                    throw new IllegalArgumentException(
                            "unexpected character after closing quote at position " + (index + 1));
                }
                if (!closedQuote) {
                    field.append(current);
                }
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("unterminated quoted field");
        }

        fields.add(finishField(field, quoted));
        return fields;
    }

    private static String finishField(StringBuilder field, boolean quoted) {
        return quoted ? field.toString() : field.toString().trim();
    }

    private static boolean isBlank(StringBuilder field) {
        for (int i = 0; i < field.length(); i++) {
            if (!Character.isWhitespace(field.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static String stripBom(String line) {
        if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }
}
