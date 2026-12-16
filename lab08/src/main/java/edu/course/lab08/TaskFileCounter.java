package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Прикладная задача для ЛР 8: читает файл задач в UTF-8
 * и возвращает число корректных записей.
 */
public final class TaskFileCounter {

    public static final String HEADER = "id;title;category;estimatedHours;status";
    private static final Set<String> STATUSES = Set.of("READY", "IN_PROGRESS", "DONE", "BLOCKED");

    public int count(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Missing header in " + path);
        }
        if (!HEADER.equals(stripBom(lines.get(0)).trim())) {
            throw new IOException("Invalid header in " + path);
        }

        int validCount = 0;
        for (int index = 1; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.isBlank()) {
                continue;
            }
            if (isValidRow(line)) {
                validCount++;
            }
        }
        return validCount;
    }

    private static boolean isValidRow(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            return false;
        }
        for (String field : fields) {
            if (field.trim().isEmpty()) {
                return false;
            }
        }
        try {
            if (Integer.parseInt(fields[3].trim()) <= 0) {
                return false;
            }
        } catch (NumberFormatException error) {
            return false;
        }
        return STATUSES.contains(fields[4].trim());
    }

    private static String stripBom(String line) {
        if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }
}
