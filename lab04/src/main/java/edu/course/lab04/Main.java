package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;

/**
 * Демонстрационный запуск ЛР 4.
 *
 * <p>Основная проверка лабораторной выполняется тестами, но этот класс
 * позволяет быстро посмотреть работу {@code equals}, {@code hashCode}
 * и {@code HashMap} из IDE.</p>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("=== ЛР 4: equals, hashCode и HashMap ===");
        demonstrateBookKey();
        demonstrateIssueRegistry();
        demonstrateCollision();
    }

    private static void demonstrateBookKey() {
        Map<Book, String> catalog = new HashMap<>();
        Book stored = new Book("978-5-00000-001-1", "Первый экземпляр");
        Book lookup = new Book("978-5-00000-001-1", "Другой экземпляр");
        catalog.put(stored, "полка A");

        System.out.println();
        System.out.println("Book:");
        System.out.println("  stored == lookup: " + (stored == lookup));
        System.out.println("  stored.equals(lookup): " + stored.equals(lookup));
        System.out.println("  значение по другому экземпляру: " + catalog.get(lookup));
    }

    private static void demonstrateIssueRegistry() {
        IssueRegistry registry = new IssueRegistry();
        registry.put(new IssueId("CORE", 1),
                new ProjectTask("CORE-1", "Реализовать registry", 8));

        System.out.println();
        System.out.println("IssueRegistry:");
        System.out.println("  найдено по равному ключу: "
                + registry.get(new IssueId("CORE", 1)));

        registry.put(new IssueId("CORE", 1),
                new ProjectTask("CORE-1", "Новая задача", 13));

        System.out.println("  после замены: " + registry.get(new IssueId("CORE", 1)));
        System.out.println("  размер: " + registry.size());
    }

    private static void demonstrateCollision() {
        IssueId first = new IssueId("A", 1000);
        IssueId second = new IssueId("B", 969);
        IssueRegistry registry = new IssueRegistry();
        registry.put(first, new ProjectTask("A-1000", "Первая задача", 3));
        registry.put(second, new ProjectTask("B-969", "Вторая задача", 4));

        System.out.println();
        System.out.println("Коллизия:");
        System.out.println("  first.equals(second): " + first.equals(second));
        System.out.println("  first.hashCode(): " + first.hashCode());
        System.out.println("  second.hashCode(): " + second.hashCode());
        System.out.println("  размер registry: " + registry.size());
        System.out.println("  первая задача: " + registry.get(new IssueId("A", 1000)));
        System.out.println("  вторая задача: " + registry.get(new IssueId("B", 969)));
    }
}
