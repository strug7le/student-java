package edu.course.lab04;

import java.util.Objects;

/**
 * Неизменяемая книга. Логическое равенство определяется только ISBN:
 * две книги с одинаковым ISBN считаются одной и той же книгой независимо
 * от названия.
 */
public final class Book {

    private final String isbn;
    private final String title;

    /**
     * Создает книгу.
     *
     * @param isbn  международный стандартный книжный номер
     * @param title название книги
     * @throws IllegalArgumentException если ISBN или название пусты
     */
    public Book(String isbn, String title) {
        this.isbn = requireText(isbn, "isbn");
        this.title = requireText(title, "title");
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    /**
     * Сравнивает книги по ISBN. Название в равенстве не участвует.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Book book)) {
            return false;
        }
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "Book{isbn='" + isbn + "', title='" + title + "'}";
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value;
    }
}
