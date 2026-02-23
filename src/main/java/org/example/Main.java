package org.example;
import java.sql.*;
import java.time.LocalDate;
public class Main {
    private static final String DB_URL      = "jdbc:postgresql://localhost:6556/coffee_shop_db";
    //private static final String DB_USER     = "postgres"; //змінюєте на ваше
    //private static final String DB_PASSWORD = "*******"; //змінюєте на ваше
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("Підключено до PostgreSQL!");
            createDatabaseSchema(conn);
            int drink1  = addNewDrink(conn, "Кава",        "Coffee",   50.0);
            int dessert1 = addNewDessert(conn, "Торт",      "Cake",     100.0);
            int barista1 = addNewBarista(conn, "Іван Петров",   "123456789", "вул. Головна 1");
            int conf1    = addNewConfectioner(conn, "Марія Сидорова", "987654321", "вул. Друга 2");
            int client1  = addNewClient(conn, "Олег Коваль", Date.valueOf("1990-01-01"), "111222333", "вул. Третя 3", 10.0);
            updateDrinkPrice(conn, drink1, 65.0);
            updateConfectionerAddressAndPhone(conn, conf1, "вул. Нова 77", "999888777");
            updateBaristaPhone(conn, barista1, "444333222");
            updateClientDiscount(conn, client1, 12.5);
            int drink2   = addNewDrink(conn, "Лате",       "Latte",    70.0);
            int drink3   = addNewDrink(conn, "Капучино",   "Cappuccino", 68.0);
            int dessert2 = addNewDessert(conn, "Еклер",     "Éclair",   45.0);
            int waiter1  = addNewWaiter(conn, "Софія Кравець", "555666777", "вул. Центральна 10");
            int barista2 = addNewBarista(conn, "Андрій Мороз", "222111000", "вул. Паркова 5");
            int client2  = addNewClient(conn, "Анна Шевченко", Date.valueOf("1995-06-15"), "888777666", "вул. Зелена 8", 5.0);

            addSchedule(conn, barista1, "Monday",    "08:00:00", "16:00:00");
            addSchedule(conn, barista1, "Tuesday",   "09:00:00", "17:00:00");
            addSchedule(conn, waiter1,  "Monday",    "10:00:00", "18:00:00");

            addOrder(conn, client1, barista1, Date.valueOf(LocalDate.now()), 180.0);
            addOrder(conn, client2, barista2, Date.valueOf(LocalDate.now()), 250.0);
            addOrder(conn, client1, barista1, Date.valueOf("2026-02-19"), 320.0);

            showAllDrinks(conn);
            showAllDesserts(conn);
            showAllBaristas(conn);
            showAllWaiters(conn);

            showClientsWhoOrderedTodayWithBarista(conn);
            showAverageOrderAmountOnDate(conn, Date.valueOf(LocalDate.now()));
            showMaxOrderAmountOnDate(conn, Date.valueOf(LocalDate.now()));
            showClientWithMaxOrderOnDate(conn, Date.valueOf(LocalDate.now()));
            showWeeklySchedule(conn);

        } catch (SQLException e) {
            System.err.println("Помилка роботи з базою: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private static void createDatabaseSchema(Connection conn) throws SQLException {
        String[] createTables = {
                "CREATE TABLE IF NOT EXISTS drinks ("
                        + "id SERIAL PRIMARY KEY, "
                        + "name_ua VARCHAR(100) NOT NULL, "
                        + "name_en VARCHAR(100) NOT NULL, "
                        + "price NUMERIC(10,2) NOT NULL)",

                "CREATE TABLE IF NOT EXISTS desserts ("
                        + "id SERIAL PRIMARY KEY, "
                        + "name_ua VARCHAR(100) NOT NULL, "
                        + "name_en VARCHAR(100) NOT NULL, "
                        + "price NUMERIC(10,2) NOT NULL)",

                "CREATE TABLE IF NOT EXISTS staff ("
                        + "id SERIAL PRIMARY KEY, "
                        + "full_name VARCHAR(150) NOT NULL, "
                        + "phone VARCHAR(30), "
                        + "address VARCHAR(200), "
                        + "position VARCHAR(50) NOT NULL "
                        + "CHECK (position IN ('barista', 'waiter', 'confectioner')))",

                "CREATE TABLE IF NOT EXISTS clients ("
                        + "id SERIAL PRIMARY KEY, "
                        + "full_name VARCHAR(150) NOT NULL, "
                        + "birth_date DATE, "
                        + "phone VARCHAR(30), "
                        + "address VARCHAR(200), "
                        + "discount NUMERIC(5,2) DEFAULT 0)",

                "CREATE TABLE IF NOT EXISTS schedule ("
                        + "id SERIAL PRIMARY KEY, "
                        + "staff_id INTEGER REFERENCES staff(id) ON DELETE CASCADE, "
                        + "weekday VARCHAR(20) NOT NULL, "
                        + "start_time TIME NOT NULL, "
                        + "end_time TIME NOT NULL)",

                "CREATE TABLE IF NOT EXISTS orders ("
                        + "id SERIAL PRIMARY KEY, "
                        + "client_id INTEGER REFERENCES clients(id), "
                        + "barista_id INTEGER REFERENCES staff(id), "
                        + "order_date DATE NOT NULL, "
                        + "total_amount NUMERIC(12,2) NOT NULL)"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String sql : createTables) {
                stmt.execute(sql);
            }
            System.out.println("Схему створено / перевірено");
        }
    }
    private static int addNewDrink(Connection conn, String ua, String en, double price) throws SQLException {
        String sql = "INSERT INTO drinks (name_ua, name_en, price) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ua);
            ps.setString(2, en);
            ps.setDouble(3, price);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                System.out.println("Додано напій: " + ua + " (id=" + id + ")");
                return id;
            }
        }
    }
    private static int addNewDessert(Connection conn, String ua, String en, double price) throws SQLException {
        String sql = "INSERT INTO desserts (name_ua, name_en, price) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ua);
            ps.setString(2, en);
            ps.setDouble(3, price);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
    private static int addNewBarista(Connection conn, String name, String phone, String address) throws SQLException {
        return addStaff(conn, name, phone, address, "barista");
    }
    private static int addNewConfectioner(Connection conn, String name, String phone, String address) throws SQLException {
        return addStaff(conn, name, phone, address, "confectioner");
    }
    private static int addNewWaiter(Connection conn, String name, String phone, String address) throws SQLException {
        return addStaff(conn, name, phone, address, "waiter");
    }
    private static int addStaff(Connection conn, String name, String phone, String address, String pos) throws SQLException {
        String sql = "INSERT INTO staff (full_name, phone, address, position) VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setString(4, pos);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                System.out.println("Додано " + pos + ": " + name + " (id=" + id + ")");
                return id;
            }
        }
    }
    private static int addNewClient(Connection conn, String name, Date birth, String phone, String addr, double disc) throws SQLException {
        String sql = "INSERT INTO clients (full_name, birth_date, phone, address, discount) VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDate(2, birth);
            ps.setString(3, phone);
            ps.setString(4, addr);
            ps.setDouble(5, disc);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
    private static void updateDrinkPrice(Connection conn, int id, double price) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE drinks SET price = ? WHERE id = ?")) {
            ps.setDouble(1, price);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
    private static void updateConfectionerAddressAndPhone(Connection conn, int id, String addr, String phone) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE staff SET address = ?, phone = ? WHERE id = ? AND position = 'confectioner'")) {
            ps.setString(1, addr);
            ps.setString(2, phone);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }
    private static void updateBaristaPhone(Connection conn, int id, String phone) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE staff SET phone = ? WHERE id = ? AND position = 'barista'")) {
            ps.setString(1, phone);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
    private static void updateClientDiscount(Connection conn, int id, double disc) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE clients SET discount = ? WHERE id = ?")) {
            ps.setDouble(1, disc);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
    private static void addSchedule(Connection conn, int staffId, String weekday, String start, String end) throws SQLException {
        String sql = "INSERT INTO schedule (staff_id, weekday, start_time, end_time) VALUES (?, ?, ?::time, ?::time)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            ps.setString(2, weekday);
            ps.setString(3, start);
            ps.setString(4, end);
            ps.executeUpdate();
        }
    }
    private static void addOrder(Connection conn, int clientId, int baristaId, Date date, double amount) throws SQLException {
        String sql = "INSERT INTO orders (client_id, barista_id, order_date, total_amount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ps.setInt(2, baristaId);
            ps.setDate(3, date);
            ps.setDouble(4, amount);
            ps.executeUpdate();
        }
    }
    private static void showAllDrinks(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM drinks ORDER BY id")) {
            System.out.println("\nНапої:");
            while (rs.next()) {
                System.out.printf("%d | %s (%s) | %.2f грн%n",
                        rs.getInt("id"), rs.getString("name_ua"), rs.getString("name_en"), rs.getDouble("price"));
            }
        }
    }
    private static void showAllDesserts(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM desserts ORDER BY id")) {
            System.out.println("\nДесерти:");
            while (rs.next()) {
                System.out.printf("%d | %s (%s) | %.2f грн%n",
                        rs.getInt("id"), rs.getString("name_ua"), rs.getString("name_en"), rs.getDouble("price"));
            }
        }
    }
    private static void showAllBaristas(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM staff WHERE position = 'barista' ORDER BY id")) {
            System.out.println("\nБаристи:");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s%n",
                        rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"), rs.getString("address"));
            }
        }
    }
    private static void showAllWaiters(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM staff WHERE position = 'waiter' ORDER BY id")) {
            System.out.println("\nОфіціанти:");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s%n",
                        rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"), rs.getString("address"));
            }
        }
    }
    private static void showClientsWhoOrderedTodayWithBarista(Connection conn) throws SQLException {
        String sql = """
            SELECT 
                c.full_name AS client, c.phone AS c_phone,
                b.full_name AS barista, b.phone AS b_phone
            FROM orders o
            JOIN clients c ON o.client_id = c.id
            JOIN staff b ON o.barista_id = b.id
            WHERE o.order_date = CURRENT_DATE
            """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nЗамовлення сьогодні (клієнт → бариста):");
            while (rs.next()) {
                System.out.printf("Клієнт: %s (%s)  ←  Бариста: %s (%s)%n",
                        rs.getString("client"), rs.getString("c_phone"),
                        rs.getString("barista"), rs.getString("b_phone"));
            }
        }
    }
    private static void showAverageOrderAmountOnDate(Connection conn, Date date) throws SQLException {
        String sql = "SELECT AVG(total_amount) AS avg FROM orders WHERE order_date = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("Середній чек на %s: %.2f грн%n", date, rs.getDouble("avg"));
                }
            }
        }
    }
    private static void showMaxOrderAmountOnDate(Connection conn, Date date) throws SQLException {
        String sql = "SELECT MAX(total_amount) AS max FROM orders WHERE order_date = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("Макс. чек на %s: %.2f грн%n", date, rs.getDouble("max"));
                }
            }
        }
    }
    private static void showClientWithMaxOrderOnDate(Connection conn, Date date) throws SQLException {
        String sql = """
            SELECT c.full_name, o.total_amount
            FROM orders o
            JOIN clients c ON o.client_id = c.id
            WHERE o.order_date = ?
            ORDER BY o.total_amount DESC
            LIMIT 1
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("Найбільше замовлення %s: %s (%.2f грн)%n",
                            date, rs.getString("full_name"), rs.getDouble("total_amount"));
                }
            }
        }
    }
    private static void showWeeklySchedule(Connection conn) throws SQLException {
        String sql = """
            SELECT s.full_name, sch.weekday, sch.start_time, sch.end_time
            FROM schedule sch
            JOIN staff s ON sch.staff_id = s.id
            ORDER BY sch.weekday, s.full_name
            """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nТижневий графік:");
            while (rs.next()) {
                System.out.printf("%-20s | %-10s | %s – %s%n",
                        rs.getString("full_name"),
                        rs.getString("weekday"),
                        rs.getTime("start_time"), rs.getTime("end_time"));
            }
        }
    }
}