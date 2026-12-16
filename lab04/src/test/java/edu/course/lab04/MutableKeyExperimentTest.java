package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Учебный эксперимент: изменяемый ключ ломает поиск в HashMap.
 *
 * <p>Класс {@link MutableIssueKey} существует только в тестах и не входит
 * в основную модель. Он нужен, чтобы показать: менять поля ключа, участвующие
 * в {@code equals}/{@code hashCode}, после добавления в map нельзя.</p>
 */
class MutableKeyExperimentTest {

    @Test
    void changingKeyFieldAfterPutMakesValueUnreachable() {
        Map<MutableIssueKey, String> map = new HashMap<>();
        MutableIssueKey key = new MutableIssueKey("CORE", 1);

        map.put(key, "задача CORE-1");
        assertTrue(map.containsKey(new MutableIssueKey("CORE", 1)));

        key.setNumber(2);

        assertNull(map.get(new MutableIssueKey("CORE", 1)));
        assertNull(map.get(new MutableIssueKey("CORE", 2)));
        assertNull(map.get(key));

        // Запись осталась в таблице, но найти ее по изменившемуся ключу уже нельзя.
        assertEquals(1, map.size());
        assertTrue(map.containsValue("задача CORE-1"));
    }

    private static final class MutableIssueKey {

        private String projectCode;
        private int number;

        private MutableIssueKey(String projectCode, int number) {
            this.projectCode = projectCode;
            this.number = number;
        }

        private void setProjectCode(String projectCode) {
            this.projectCode = projectCode;
        }

        private void setNumber(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MutableIssueKey that)) {
                return false;
            }
            return number == that.number && Objects.equals(projectCode, that.projectCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(projectCode, number);
        }
    }
}
