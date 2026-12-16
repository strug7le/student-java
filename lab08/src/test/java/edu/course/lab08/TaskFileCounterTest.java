package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TaskFileCounterTest {

    @TempDir
    Path tempDir;

    private final TaskFileCounter counter = new TaskFileCounter();

    @Test
    void countsOnlyValidRows() throws IOException {
        Path file = tempDir.resolve("tasks.txt");
        Files.write(file, List.of(
                TaskFileCounter.HEADER,
                "T-101;Prepare release;backend;8;READY",
                "",
                "T-102;Bad hours;backend;many;READY",
                "T-103;Wrong status;backend;2;WAITING",
                "T-104;;backend;2;READY",
                "T-105;Fix login;frontend;3;DONE"), StandardCharsets.UTF_8);

        assertEquals(2, counter.count(file));
    }

    @Test
    void invalidHeaderThrowsIOException() throws IOException {
        Path file = tempDir.resolve("bad-header.txt");
        Files.write(file, List.of(
                "id;title",
                "T-101;Prepare release"), StandardCharsets.UTF_8);

        assertThrows(IOException.class, () -> counter.count(file));
    }

    @Test
    void missingFileThrowsNoSuchFileException() {
        Path missing = tempDir.resolve("missing.txt");

        assertThrows(NoSuchFileException.class, () -> counter.count(missing));
    }
}
