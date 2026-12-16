package edu.course.lab06;

/**
 * Универсальный контейнер для одного значения.
 *
 * @param <T> тип хранимого значения
 */
public final class Box<T> {

    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }
}
