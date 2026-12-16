package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Учебный каркас: оба метода реализует студент в ЛР 8. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            try {
                R value = function.apply(inputs.get(index));
                results.add(TaskResult.success(index, value));
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");

        List<Future<R>> futures = new ArrayList<>(inputs.size());
        try {
            for (T input : inputs) {
                Callable<R> task = () -> function.apply(input);
                futures.add(executor.submit(task));
            }
        } catch (RuntimeException error) {
            cancelAll(futures);
            throw error;
        }

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int index = 0; index < futures.size(); index++) {
            try {
                R value = futures.get(index).get();
                results.add(TaskResult.success(index, value));
            } catch (ExecutionException error) {
                Throwable cause = error.getCause();
                Exception failure = cause instanceof Exception exception ? exception : error;
                results.add(TaskResult.failure(index, failure));
            } catch (InterruptedException error) {
                cancelAll(futures);
                Thread.currentThread().interrupt();
                throw error;
            }
        }
        return results;
    }

    private static void cancelAll(List<? extends Future<?>> futures) {
        for (Future<?> future : futures) {
            future.cancel(true);
        }
    }
}
