# Лабораторная работа 7: Лямбды и Stream API

Условие: [`assignments/lab07-stream-api.md`](../assignments/lab07-stream-api.md).

Из корня репозитория запустите:

```bash
./mvnw -pl lab07 test
```

Windows PowerShell: `.\\mvnw.cmd -pl lab07 test`.

Основной код размещайте в `src/main/java/edu/course/lab07/`, тесты — в `src/test/java/edu/course/lab07/`. В начале каждого Java-файла укажите `package edu.course.lab07;`.

Модуль независим от остальных лабораторных. Если нужны модели из предыдущей работы, перенесите и при необходимости адаптируйте только нужные классы в этот модуль. Начальная успешная сборка не является выполнением задания: создайте реализацию и собственные тесты по условию.

## Реализация

- `DataAnalytics` использует последовательные Stream API конвейеры без обычных циклов, `parallelStream` и изменения внешних коллекций.
- `filterByStatus` и `sortedByHoursAndId` возвращают новые списки через терминальную операцию `toList()`.
- `sortedCategories` нормализует категории через `trim()`, удаляет дубликаты `distinct()` и сортирует.
- `countByCategory` использует `Collectors.groupingBy` и `Collectors.counting`.
- `maxByHours` возвращает `Optional<Task>`, поэтому отсутствие подходящего элемента обрабатывается явно.
- Входной список не изменяется: все операции создают новые результаты.
