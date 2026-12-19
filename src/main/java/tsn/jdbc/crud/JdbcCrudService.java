package tsn.jdbc.crud;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Простой сервис CRUD-операций над таблицей my_books через PreparedStatement.
 * Все запросы параметризованы (защита от SQL-инъекций), а вывод таблицы универсален через ResultSetMetaData.
 */
public class JdbcCrudService {

    private final String url;
    private final String user;
    private final String password;

    public JdbcCrudService(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Создаёт сервис на основе файла src/main/resources/db.properties (с учётом переменных окружения).
     */
    public static JdbcCrudService fromConfig() {
        Properties props = new Properties();
        try (InputStream in = JdbcCrudService.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать /db.properties", e);
        }
        return new JdbcCrudService(
                resolve(props, "db.url", "DB_URL"),
                resolve(props, "db.user", "DB_USER"),
                resolve(props, "db.password", "DB_PASSWORD")
        );
    }

    /**
     * Открывает новое JDBC-соединение с базой данных.
     */
    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Читает все строки таблицы my_books и возвращает их в виде форматированного текста.
     */
    public String readAllAsText() throws SQLException {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM my_books ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            return formatResultSet(rs);
        }
    }

    /**
     * Добавляет новую запись в таблицу my_books и возвращает сгенерированный id.
     */
    public int insert(String name, String author) throws SQLException {
        String sql = "INSERT INTO my_books (name, author) VALUES (?, ?)";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Передаём значения через параметры '?', чтобы исключить SQL-инъекции
            ps.setString(1, name);
            ps.setString(2, author);
            ps.executeUpdate();

            // Считываем автоматически присвоенный идентификатор новой строки
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    /**
     * Удаляет запись из таблицы по её числовому идентификатору id.
     */
    public int deleteById(int id) throws SQLException {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM my_books WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /**
     * Изменяет название и автора у существующей записи с указанным id.
     */
    public int update(int id, String newName, String newAuthor) throws SQLException {
        String sql = "UPDATE my_books SET name = ?, author = ? WHERE id = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setString(2, newAuthor);
            ps.setInt(3, id);
            return ps.executeUpdate();
        }
    }

    /**
     * Выполняет поиск записей по фрагменту названия с сортировкой по убыванию (DESC).
     * Спецсимволы LIKE (%, _, !) экранируются, а параметр передаётся через PreparedStatement.
     */
    public String filterByNameDesc(String fragment) throws SQLException {
        String sql = "SELECT * FROM my_books WHERE name LIKE ? ESCAPE '!' ORDER BY name DESC";
        String safe = fragment.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + safe + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return formatResultSet(rs);
            }
        }
    }

    /**
     * Универсально превращает любой ResultSet в текстовую таблицу (работает с любыми столбцами).
     */
    private static String formatResultSet(ResultSet rs) throws SQLException {
        StringBuilder sb = new StringBuilder();
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();

        // Заголовки столбцов
        for (int j = 1; j <= cols; j++) {
            sb.append(meta.getColumnLabel(j)).append("\t\t");
        }
        sb.append(System.lineSeparator());

        // Строки данных
        while (rs.next()) {
            for (int j = 1; j <= cols; j++) {
                sb.append(rs.getString(j)).append("\t\t");
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    /**
     * Берёт параметр из -D, затем из переменной окружения, иначе – из db.properties.
     */
    private static String resolve(Properties props, String key, String envName) {
        String val = System.getProperty(key);
        if (val == null || val.isBlank()) {
            val = System.getenv(envName);
        }
        if (val != null && !val.isBlank()) {
            return val.trim();
        }
        return props.getProperty(key, "").trim();
    }
}
