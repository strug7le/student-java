package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskFileLoaderTest {

    @TempDir
    Path tempDir;

    private final TaskFileLoader loader = new TaskFileLoader();

    @Test
    void loadsValidFile() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-101;Prepare release;backend;8;READY",
                "T-102;Fix login form;frontend;3;IN_PROGRESS"));

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertFalse(result.hasErrors());
        assertTrue(result.getErrors().isEmpty());

        Task first = result.getTasks().get(0);
        assertEquals("T-101", first.getId());
        assertEquals("Prepare release", first.getTitle());
        assertEquals("backend", first.getCategory());
        assertEquals(8, first.getEstimatedHours());
        assertEquals(TaskStatus.READY, first.getStatus());

        Task second = result.getTasks().get(1);
        assertEquals("T-102", second.getId());
        assertEquals("Fix login form", second.getTitle());
        assertEquals("frontend", second.getCategory());
        assertEquals(3, second.getEstimatedHours());
        assertEquals(TaskStatus.IN_PROGRESS, second.getStatus());
    }

    @Test
    void readsUnicodeTextInUtf8() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-201;Подготовка релиза;бэкенд;6;READY"));

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getTasks().size());
        Task task = result.getTasks().get(0);
        assertEquals("Подготовка релиза", task.getTitle());
        assertEquals("бэкенд", task.getCategory());
    }

    @Test
    void reportsEmptyField() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-301;;backend;4;READY"));

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("title", error.getField());
        assertTrue(error.getMessage().contains("blank"));
    }

    @Test
    void reportsInvalidNumber() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-302;Prepare release;backend;many;READY"));

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("estimatedHours", error.getField());
        assertTrue(error.getMessage().contains("integer"));
    }

    @Test
    void reportsNonPositiveHours() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-303;Prepare release;backend;0;READY"));

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("estimatedHours", error.getField());
        assertTrue(error.getMessage().contains("positive"));
    }

    @Test
    void reportsUnknownStatus() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-304;Prepare release;backend;8;WAITING"));

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("status", error.getField());
        assertTrue(error.getMessage().contains("WAITING"));
    }

    @Test
    void reportsWrongColumnCount() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-305;Prepare release;backend;8"));

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("row", error.getField());
        assertTrue(error.getMessage().contains("5"));
        assertTrue(error.getMessage().contains("4"));
    }

    @Test
    void keepsValidRowsAndCollectsErrorsForInvalidRows() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-401;First valid task;backend;8;READY",
                "",
                "T-402;Bad hours;backend;many;READY",
                "T-403;Second valid task;frontend;5;DONE",
                "T-404;Bad status;backend;2;FINISHED",
                "T-405;Too few fields;backend",
                "T-406;;backend;4;READY"));

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals("T-401", result.getTasks().get(0).getId());
        assertEquals("T-403", result.getTasks().get(1).getId());

        List<ValidationError> errors = result.getErrors();
        assertEquals(4, errors.size());
        assertEquals(4, errors.get(0).getLineNumber());
        assertEquals("estimatedHours", errors.get(0).getField());
        assertEquals(6, errors.get(1).getLineNumber());
        assertEquals("status", errors.get(1).getField());
        assertEquals(7, errors.get(2).getLineNumber());
        assertEquals("row", errors.get(2).getField());
        assertEquals(8, errors.get(3).getLineNumber());
        assertEquals("title", errors.get(3).getField());
    }

    @Test
    void missingFileThrowsDataLoadingExceptionWithCause() {
        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException exception = assertThrows(
                DataLoadingException.class, () -> loader.load(missing));

        assertTrue(exception.getMessage().contains(missing.toString()));
        Throwable cause = exception.getCause();
        assertNotNull(cause);
        assertInstanceOf(NoSuchFileException.class, cause);
    }

    @Test
    void invalidHeaderThrowsDataLoadingException() throws IOException {
        Path file = writeFile(List.of(
                "id;title;status",
                "T-501;Task;READY"));

        DataLoadingException exception = assertThrows(
                DataLoadingException.class, () -> loader.load(file));

        assertTrue(exception.getMessage().contains("header"));
    }

    @Test
    void supportsQuotedFieldsWithDelimiterInside() throws IOException {
        Path file = writeFile(List.of(
                TaskFileLoader.HEADER,
                "T-601;\"Prepare; release\";backend;8;READY",
                "T-602;\"Fix \"\"critical\"\" bug\";frontend;2;DONE"));

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getTasks().size());
        assertEquals("Prepare; release", result.getTasks().get(0).getTitle());
        assertEquals("Fix \"critical\" bug", result.getTasks().get(1).getTitle());
    }

    private Path writeFile(List<String> lines) throws IOException {
        Path file = tempDir.resolve("tasks.txt");
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }
}
