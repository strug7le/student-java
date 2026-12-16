package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void storesStringValue() {
        Box<String> box = new Box<>("java");

        assertEquals("java", box.get());

        box.set("maven");
        assertEquals("maven", box.get());
    }

    @Test
    void storesIntegerValue() {
        Box<Integer> box = new Box<>(10);

        assertEquals(10, box.get());

        box.set(20);
        assertEquals(20, box.get());
    }

    // Некомпилируемая строка: Box<String> wrong = new Box<>(10);
    // Параметр типа предотвращает передачу Integer туда, где ожидается String.
}
