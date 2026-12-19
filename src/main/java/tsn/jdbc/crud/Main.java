package tsn.jdbc.crud;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/**
 * Консольная JDBC CRUD-программа (учебный пример PP_LAB2 / KDK10_LAB2):
 * чтение, добавление, удаление, изменение и фильтрация записей в MySQL.
 */
public class Main {

    public static void main(String[] args) {
        // Принудительно включаем UTF-8 для вывода кириллицы в консоли NetBeans на JDK 17
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        // Инициализируем сервис работы с БД из файла db.properties
        JdbcCrudService db = JdbcCrudService.fromConfig();

        try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            // 1. Вывод исходного состояния таблицы
            System.out.println("Начальная таблица БД:");
            System.out.println(db.readAllAsText());

            // 2. Добавление новой записи
            System.out.println("Добавление новой записи (Enter – пропустить):");
            System.out.print("Название книги: ");
            String name = readTrimmed(in);
            System.out.print("Автор: ");
            String author = readTrimmed(in);
            if (!name.isEmpty() && !author.isEmpty()) {
                int newId = db.insert(name, author);
                System.out.println("Добавлена запись id = " + newId);
            }
            System.out.println("\nПосле добавления:");
            System.out.println(db.readAllAsText());

            // 3. Удаление записи по id
            System.out.print("Введите id записи для удаления (Enter – пропустить): ");
            Integer delId = parseIntOrNull(readTrimmed(in));
            if (delId != null) {
                System.out.println("Удалено записей: " + db.deleteById(delId));
            }
            System.out.println("\nПосле удаления:");
            System.out.println(db.readAllAsText());

            // 4. Изменение выбранной записи по id
            System.out.print("Введите id записи для изменения (Enter – пропустить): ");
            Integer updId = parseIntOrNull(readTrimmed(in));
            if (updId != null) {
                System.out.print("Новое название: ");
                String newName = readTrimmed(in);
                System.out.print("Новый автор: ");
                String newAuthor = readTrimmed(in);
                System.out.println("Обновлено записей: " + db.update(updId, newName, newAuthor));
            }
            System.out.println("\nПосле изменения:");
            System.out.println(db.readAllAsText());

            // 5. Фильтрация по фрагменту названия и сортировка по убыванию
            System.out.print("Введите фрагмент названия для фильтрации: ");
            String filter = readTrimmed(in);
            System.out.println("\nТаблица с фильтром и сортировкой (DESC):");
            System.out.println(db.filterByNameDesc(filter));
        } catch (SQLException e) {
            System.err.println("Ошибка доступа к базе данных: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Ошибка консольного ввода: " + e.getMessage());
        } finally {
            // Завершаем фоновый поток очистки соединений MySQL без предупреждений Maven
            AbandonedConnectionCleanupThread.checkedShutdown();
        }
    }

    /**
     * Считывает строку с клавиатуры и убирает лишние пробелы по краям.
     */
    private static String readTrimmed(BufferedReader in) throws IOException {
        String line = in.readLine();
        return line == null ? "" : line.trim();
    }

    /**
     * Преобразует введённую строку в целое число или возвращает null, если ввод пуст/некорректен.
     */
    private static Integer parseIntOrNull(String s) {
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            System.out.println("Некорректный числовой id, шаг пропущен.");
            return null;
        }
    }
}
