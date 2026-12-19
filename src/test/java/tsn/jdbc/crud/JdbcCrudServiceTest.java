package tsn.jdbc.crud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Модульные тесты JUnit 5 для проверки CRUD-операций и защиты от SQL-инъекций (на встроенной БД H2).
 */
class JdbcCrudServiceTest {

    private static final String URL = "jdbc:h2:mem:pp_lab2_simple;MODE=MySQL;DB_CLOSE_DELAY=-1";
    private JdbcCrudService service;

    @BeforeEach
    void setUp() throws SQLException {
        // Перед каждым тестом пересоздаём чистую тестовую таблицу my_books в памяти
        service = new JdbcCrudService(URL, "sa", "");
        try (Connection conn = DriverManager.getConnection(URL, "sa", "");
             Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS my_books");
            st.execute("CREATE TABLE my_books (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150), author VARCHAR(150))");
            st.execute("INSERT INTO my_books (name, author) VALUES ('Effective Java', 'Joshua Bloch')");
            st.execute("INSERT INTO my_books (name, author) VALUES ('Java Concurrency', 'Brian Goetz')");
        }
    }

    @Test
    void performsCrudOperationsSafely() throws SQLException {
        // Проверяем вставку, обновление, фильтрацию и удаление записи
        int id = service.insert("Алгоритмы", "Кормен");
        assertTrue(id > 0);
        assertEquals(1, service.update(id, "Алгоритмы и структуры данных", "Т. Кормен"));
        assertTrue(service.filterByNameDesc("Алгоритмы").contains("Т. Кормен"));
        assertEquals(1, service.deleteById(id));
    }

    @Test
    void blocksSqlInjectionInLikeFilter() throws SQLException {
        // Попытка SQL-инъекции не должна вернуть все записи таблицы
        String result = service.filterByNameDesc("' OR '1'='1");
        assertFalse(result.contains("Effective Java"));
        assertFalse(result.contains("Java Concurrency"));
    }
}
