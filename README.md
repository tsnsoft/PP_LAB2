# PP_LAB2 (JDBC CRUD + PreparedStatement)

Учебная консольная программа на Java для работы с MySQL через JDBC: чтение, вставка, удаление, изменение и безопасная фильтрация с сортировкой (**Apache Maven**, **JDK 17 / 21 / 25 LTS**, **JUnit 5**).

> Прежняя версия проекта (NetBeans Ant + JDK 11) сохранена в теге [`v1-ant`](../../tree/v1-ant).

## Скриншоты

![Консольная работа с MySQL](screenshot2.png)

![Тесты JUnit 5 (CRUD и защита от SQL-инъекций)](screenshot1.png)

## Структура проекта

- `src/main/java/tsn/jdbc/crud/JdbcCrudService.java` – операции `SELECT`, `INSERT`, `UPDATE`, `DELETE` и фильтрация `LIKE` строго через `PreparedStatement` (защита от SQL-инъекций).
- `src/main/java/tsn/jdbc/crud/Main.java` – консольный сценарий работы с таблицей `my_books`.
- `src/main/resources/db.properties` и `schema.sql` – настройки БД и SQL-скрипт.
- `src/test/java/tsn/jdbc/crud/JdbcCrudServiceTest.java` – модульные тесты JUnit 5 на встроенной H2.

## Запуск

В **Apache NetBeans** откройте проект через `pom.xml`, задайте пароль в `db.properties` (или `DB_PASSWORD`) и нажмите **Run (F6)**:

```bash
mvn clean test
mvn exec:java
mvn package
java -jar target/tsn-jdbc-crud-lab-2.0.0.jar
```
