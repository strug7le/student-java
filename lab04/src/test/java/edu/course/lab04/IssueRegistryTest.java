package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IssueRegistryTest {

    @Test
    void registrySupportsBasicOperations() {
        IssueRegistry registry = new IssueRegistry();
        IssueId id = new IssueId("CORE", 1);
        ProjectTask task = new ProjectTask("CORE-1", "Реализовать registry", 8);

        assertTrue(registry.isEmpty());
        assertEquals(0, registry.size());

        registry.put(id, task);

        assertSame(task, registry.get(id));
        assertTrue(registry.contains(new IssueId("CORE", 1)));
        assertEquals(1, registry.size());
        assertFalse(registry.isEmpty());

        assertSame(task, registry.remove(id));
        assertFalse(registry.contains(id));
        assertNull(registry.get(id));
        assertEquals(0, registry.size());
    }

    @Test
    void missingKeyReturnsNull() {
        IssueRegistry registry = new IssueRegistry();

        assertNull(registry.get(new IssueId("CORE", 100)));
        assertFalse(registry.contains(new IssueId("CORE", 100)));
        assertNull(registry.remove(new IssueId("CORE", 100)));
    }

    @Test
    void twoDifferentInstancesOfEqualKeyFindSameValue() {
        IssueId storedKey = new IssueId("CORE", 1);
        IssueId lookupKey = new IssueId("CORE", 1);
        ProjectTask task = new ProjectTask("CORE-1", "Задача", 5);
        IssueRegistry registry = new IssueRegistry();

        assertNotSame(storedKey, lookupKey);
        assertEquals(storedKey, lookupKey);

        registry.put(storedKey, task);

        assertSame(task, registry.get(lookupKey));
        assertTrue(registry.contains(lookupKey));
    }

    @Test
    void repeatedPutWithEqualKeyReplacesValueWithoutGrowingSize() {
        IssueRegistry registry = new IssueRegistry();
        ProjectTask first = new ProjectTask("CORE-1", "Старая задача", 5);
        ProjectTask replacement = new ProjectTask("CORE-1", "Новая задача", 13);

        registry.put(new IssueId("CORE", 1), first);
        registry.put(new IssueId("CORE", 1), replacement);

        assertEquals(1, registry.size());
        assertSame(replacement, registry.get(new IssueId("CORE", 1)));
        assertNotSame(first, registry.get(new IssueId("CORE", 1)));
    }

    @Test
    void unequalKeysWithSameHashCodeKeepDifferentValues() {
        // Objects.hash("A", 1000) == Objects.hash("B", 969) == 3976:
        // ключи разные, но намеренно попадают в одну корзину HashMap.
        IssueId firstKey = new IssueId("A", 1000);
        IssueId secondKey = new IssueId("B", 969);
        ProjectTask firstTask = new ProjectTask("A-1000", "Первая задача", 3);
        ProjectTask secondTask = new ProjectTask("B-969", "Вторая задача", 4);
        IssueRegistry registry = new IssueRegistry();

        assertEquals(firstKey.hashCode(), secondKey.hashCode());
        assertNotEquals(firstKey, secondKey);

        registry.put(firstKey, firstTask);
        registry.put(secondKey, secondTask);

        assertEquals(2, registry.size());
        assertSame(firstTask, registry.get(new IssueId("A", 1000)));
        assertSame(secondTask, registry.get(new IssueId("B", 969)));
    }
}
