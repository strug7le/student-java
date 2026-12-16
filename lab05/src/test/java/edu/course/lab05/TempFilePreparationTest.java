package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TempFilePreparationTest {

    @TempDir
    Path tempDir;

    @Test
    void readsUtf8FileFromTempDirectory() throws IOException {
        Path file = createNumbersFile();

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of("10", "bad", "20"), lines);
    }

    @Test
    void convertsNumericLinesWithOrdinaryLoop() throws IOException {
        Path file = tempDir.resolve("valid-numbers.txt");
        Files.write(file, List.of("10", "20"), StandardCharsets.UTF_8);

        List<Integer> numbers = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            numbers.add(Integer.parseInt(line));
        }

        assertEquals(List.of(10, 20), numbers);
    }

    @Test
    void badLineCausesNumberFormatException() throws IOException {
        Path file = createNumbersFile();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertThrows(NumberFormatException.class, () -> {
            for (String line : lines) {
                Integer.parseInt(line);
            }
        });
    }

    private Path createNumbersFile() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        return file;
    }
}
