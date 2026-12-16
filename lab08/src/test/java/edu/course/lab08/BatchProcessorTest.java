package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchProcessorTest {

    @TempDir
    Path tempDir;

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void emptyInputReturnsEmptyResults() throws Exception {
        TaskFunction<Integer, Integer> function = value -> value * 2;

        assertTrue(processor.processSequentially(List.of(), function).isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(List.of(), function, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void sequentialProcessingPreservesOrderAndCollectsError() {
        IllegalArgumentException failure = new IllegalArgumentException("bad value");
        TaskFunction<Integer, Integer> function = value -> {
            if (value == 2) {
                throw failure;
            }
            return value * 10;
        };

        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of(1, 2, 3), function);

        assertEquals(3, results.size());
        assertTrue(results.get(0).isSuccess());
        assertEquals(0, results.get(0).index());
        assertEquals(10, results.get(0).value());

        assertFalse(results.get(1).isSuccess());
        assertEquals(1, results.get(1).index());
        assertSame(failure, results.get(1).error());

        assertTrue(results.get(2).isSuccess());
        assertEquals(2, results.get(2).index());
        assertEquals(30, results.get(2).value());
    }

    @Test
    void concurrentProcessingPreservesOrderWhenTasksFinishOutOfOrder() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch secondFinished = new CountDownLatch(1);
        try {
            TaskFunction<Integer, String> function = input -> {
                if (input == 1) {
                    if (!secondFinished.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("second task did not finish");
                    }
                    return "first";
                }
                if (input == 2) {
                    secondFinished.countDown();
                    return "second";
                }
                return "other";
            };

            List<TaskResult<String>> results = new BatchProcessor<Integer, String>()
                    .processConcurrently(List.of(1, 2), function, executor);

            assertEquals(2, results.size());
            assertTrue(results.get(0).isSuccess());
            assertEquals(0, results.get(0).index());
            assertEquals("first", results.get(0).value());
            assertTrue(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertEquals("second", results.get(1).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentProcessingKeepsSuccessfulResultsWhenOneTaskFails() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        IllegalStateException failure = new IllegalStateException("broken input");
        try {
            TaskFunction<Integer, Integer> function = value -> {
                if (value == 2) {
                    throw failure;
                }
                return value * value;
            };

            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3), function, executor);

            assertEquals(3, results.size());
            assertEquals(1, results.get(0).value());
            assertFalse(results.get(1).isSuccess());
            assertSame(failure, results.get(1).error());
            assertEquals(9, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void inputListIsNotChanged() throws Exception {
        List<Integer> inputs = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> copy = new ArrayList<>(inputs);
        TaskFunction<Integer, Integer> function = value -> value + 1;

        processor.processSequentially(inputs, function);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(inputs, function, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(copy, inputs);
    }

    @Test
    void processorDoesNotShutDownCallerExecutor() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of(1, 2), value -> value, executor);

            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }

    @Test
    void processesMultipleTaskFilesWithPartialSourceError() throws Exception {
        Path first = writeFile("first.txt", List.of(
                TaskFileCounter.HEADER,
                "T-101;Prepare release;backend;8;READY",
                "T-102;Fix login;frontend;3;DONE"));
        Path broken = writeFile("broken.txt", List.of(
                "wrong;header",
                "T-301;Task;backend;1;READY"));
        Path third = writeFile("third.txt", List.of(
                TaskFileCounter.HEADER,
                "T-201;Write docs;backend;2;IN_PROGRESS",
                "T-202;Invalid row"));

        TaskFileCounter counter = new TaskFileCounter();
        List<Path> files = List.of(first, broken, third);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = new BatchProcessor<Path, Integer>()
                    .processConcurrently(files, counter::count, executor);

            assertEquals(3, results.size());
            assertTrue(results.get(0).isSuccess());
            assertEquals(2, results.get(0).value());
            assertFalse(results.get(1).isSuccess());
            assertInstanceOf(IOException.class, results.get(1).error());
            assertTrue(results.get(2).isSuccess());
            assertEquals(1, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    private Path writeFile(String name, List<String> lines) throws IOException {
        Path file = tempDir.resolve(name);
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }
}
