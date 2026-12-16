package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Учебный стек на основе {@link ArrayList}.
 *
 * @param <T> тип элементов стека
 */
public final class Stack<T> {

    private final List<T> elements = new ArrayList<>();

    public void push(T value) {
        elements.add(Objects.requireNonNull(value, "value"));
    }

    public T pop() {
        requireNotEmpty();
        return elements.remove(elements.size() - 1);
    }

    public T peek() {
        requireNotEmpty();
        return elements.get(elements.size() - 1);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    private void requireNotEmpty() {
        if (elements.isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
    }
}
