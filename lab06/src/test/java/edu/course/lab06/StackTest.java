package edu.course.lab06;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushPeekAndPopFollowLifoOrder() {
        Stack<String> stack = new Stack<>();

        stack.push("first");
        stack.push("second");

        assertEquals(2, stack.size());
        assertFalse(stack.isEmpty());
        assertEquals("second", stack.peek());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.peek());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithDifferentTypeArguments() {
        Stack<String> strings = new Stack<>();
        Stack<Integer> integers = new Stack<>();

        strings.push("text");
        integers.push(42);

        assertEquals("text", strings.pop());
        assertEquals(42, integers.pop());
    }

    @Test
    void popAndPeekOnEmptyStackThrowNoSuchElementException() {
        Stack<Integer> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> stack.peek());
    }

    @Test
    void pushRejectsNull() {
        Stack<String> stack = new Stack<>();

        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertTrue(stack.isEmpty());
    }
}
