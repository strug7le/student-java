package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IssueIdTest {

    @Test
    void equalIdsHaveSameHashCode() {
        IssueId first = new IssueId("CORE", 7);
        IssueId second = new IssueId("CORE", 7);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new IssueId("CORE", 8));
        assertNotEquals(first, new IssueId("WEB", 7));
    }

    @Test
    void equalsReturnsFalseForNull() {
        IssueId id = new IssueId("CORE", 7);

        assertFalse(id.equals(null));
    }

    @Test
    void equalsReturnsFalseForOtherType() {
        IssueId id = new IssueId("CORE", 7);

        assertFalse(id.equals("CORE-7"));
        assertFalse(id.equals(Integer.valueOf(7)));
    }

    @Test
    void constructorRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new IssueId(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new IssueId("", 1));
        assertThrows(IllegalArgumentException.class, () -> new IssueId("   ", 1));
        assertThrows(IllegalArgumentException.class, () -> new IssueId("CORE", 0));
        assertThrows(IllegalArgumentException.class, () -> new IssueId("CORE", -1));
    }
}
