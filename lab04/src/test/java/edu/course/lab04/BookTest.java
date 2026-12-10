package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookTest {

    @Test
    void valueStoredByOneBookIsFoundByAnotherBookWithSameIsbn() {
        Map<Book, String> catalog = new HashMap<>();

        catalog.put(new Book("978-5-00000-001-1", "Первый экземпляр"), "полка A");

        String shelf = catalog.get(new Book("978-5-00000-001-1", "Другое название"));

        assertEquals("полка A", shelf);
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book first = new Book("978-5-00000-001-1", "Книга");
        Book second = new Book("978-5-00000-002-8", "Книга");

        assertFalse(first.equals(second));
        assertNotEquals(first, second);
    }

    @Test
    void booksWithSameIsbnHaveSameHashCodeRegardlessOfTitle() {
        Book first = new Book("978-5-00000-001-1", "Одно название");
        Book second = new Book("978-5-00000-001-1", "Совсем другое название");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertTrue(first.equals(first));
    }

    @Test
    void equalsReturnsFalseForNullAndOtherType() {
        Book book = new Book("978-5-00000-001-1", "Книга");

        assertFalse(book.equals(null));
        assertFalse(book.equals("978-5-00000-001-1"));
    }
}
