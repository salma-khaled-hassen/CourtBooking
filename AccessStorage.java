import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
public class AccessStorage implements DataStorage {
    private final Connection conn;
    public AccessStorage(String dbFile) throws Exception {
        // Load UCanAccess Driver
        Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        // Connect to Access Database
        conn = DriverManager.getConnection(
                "jdbc:ucanaccess://" + dbFile + ";newdatabaseversion=V2010"
        );
        createTablesIfMissing();
    }
    private void createTablesIfMissing() throws SQLException {
        try (Statement st = conn.createStatement()) {
            if (!tableExists("Courts")) {
                st.executeUpdate(
                        "CREATE TABLE Courts (" +
                                "id INTEGER PRIMARY KEY, " +
                                "court_name VARCHAR(100), " +
                                "court_type VARCHAR(30), " +
                                "price_per_hour DOUBLE)"
                );
            }
            if (!tableExists("Bookings")) {
                st.executeUpdate(
                        "CREATE TABLE Bookings (" +
                                "id INTEGER PRIMARY KEY, " +
                                "court_id INTEGER, " +
                                "customer VARCHAR(100), " +
                                "phone VARCHAR(30), " +
                                "book_date VARCHAR(10), " +
                                "start_time VARCHAR(5), " +
                                "end_time VARCHAR(5))"
                );
            }
        }
    }
    private boolean tableExists(String name) throws SQLException {
        try (ResultSet rs = conn.getMetaData().getTables(
                null, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                if (rs.getString("TABLE_NAME").equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }
    @Override
    public void addCourt(Court c) throws SQLException {
        String sql = "INSERT INTO Courts " +
                "(id, court_name, court_type, price_per_hour) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getType());
            ps.setDouble(4, c.getPricePerHour());
            ps.executeUpdate();
        }
    }
    @Override
    public List<Court> loadCourts() throws SQLException {
        List<Court> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, court_name, court_type, price_per_hour " +
                             "FROM Courts ORDER BY id")) {
            while (rs.next()) {
                list.add(Court.create(
                        rs.getString("court_type"),
                        rs.getInt("id"),
                        rs.getString("court_name"),
                        rs.getDouble("price_per_hour")
                ));
            }
        }
        return list;
    }
    @Override
    public void addBooking(Booking b) throws SQLException {
        String sql = "INSERT INTO Bookings " +
                "(id, court_id, customer, phone, book_date, start_time, end_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getId());
            ps.setInt(2, b.getCourt().getId());
            ps.setString(3, b.getCustomerName());
            ps.setString(4, b.getPhone());
            ps.setString(5, b.getDate().toString());
            ps.setString(6, b.getStart().toString());
            ps.setString(7, b.getEnd().toString());
            ps.executeUpdate();
        }
    }
    @Override
    public void deleteBooking(int bookingId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM Bookings WHERE id = ?")) {
            ps.setInt(1, bookingId);
            ps.executeUpdate();
        }
    }
    @Override
    public List<Booking> loadBookings(List<Court> courts)
            throws SQLException {

        Map<Integer, Court> byId = new HashMap<>();
        for (Court c : courts) {
            byId.put(c.getId(), c);
        }
        List<Booking> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM Bookings ORDER BY id")) {
            while (rs.next()) {
                Court c = byId.get(rs.getInt("court_id"));
                if (c == null) {
                    continue;
                }
                list.add(new Booking(
                        rs.getInt("id"),
                        c,
                        rs.getString("customer"),
                        rs.getString("phone"),
                        LocalDate.parse(rs.getString("book_date")),
                        LocalTime.parse(rs.getString("start_time")),
                        LocalTime.parse(rs.getString("end_time"))
                ));
            }
        }
        return list;
    }
    @Override
    public void close() {
        try {
            conn.close();
        } catch (SQLException ignored) {
        }
    }
}
