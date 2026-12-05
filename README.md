# CampusBooking

Учебный Java-проект для бронирования аудиторий с учётом вместимости, оборудования и расписания.
Выполнил: Ткачук Владислав Артёмович
Группа: 2024-ФГиИБ-ИБ-1б

## Запуск и тесты

Нужны JDK 17+ и Maven 3.9+. Выполняйте команды из папки `CampusBooking_Starter`, где лежит `pom.xml`.

```powershell
mvn test
java -cp target/classes ru.edu.campus.App legacy
java -cp target/classes ru.edu.campus.App modern
```

`mvn test` компилирует проект и запускает 16 тестов. Для запуска демонстрации без тестов сначала выполните `mvn compile`. Без аргумента приложение использует `legacy`.

Оба источника выбирают `E201` для гибридной лекции 1 декабря 2026 года в 09:30–10:00. Журнал и уведомления выводят в консоль события создания и отмены этой брони.

## Паттерны

- **Strategy** — `RoomSelectionPolicy` задаёт правила пригодности аудитории для `LECTURE`, `EXAM`, `LAB` и `HYBRID`.
- **Adapter** — `LegacyTimetableAdapter` и `ModernTimetableAdapter` приводят данные поставщиков к общему интерфейсу `Timetable`.
- **Observer** — `BookingService` передаёт события `CREATED` и `CANCELLED` подписчикам, которых получает через конструктор. В `App` подключены журнал и уведомления.
