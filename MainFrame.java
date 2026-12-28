import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
public class MainFrame extends JFrame {
    private final BookingManager manager;
    private DefaultTableModel courtsModel, bookingsModel;
    private JComboBox<Court> courtCombo;
    private JTextField dayField;
    private JLabel priceLabel;
    public MainFrame(BookingManager manager) {
        super("Court Booking System");
        this.manager = manager;
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Courts", buildCourtsTab());
        tabs.addTab("New Booking", buildBookingTab());
        tabs.addTab("Today's Bookings", buildTodayTab());
        setContentPane(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 520);
        setLocationRelativeTo(null);
        refreshCourts();
        refreshBookings();
    }
    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
    // ---------------- Courts tab ----------------
    private JPanel buildCourtsTab() {
        courtsModel = model("#", "Name", "Type", "Price / hour");
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(new JTable(courtsModel)), BorderLayout.CENTER);
        JTextField nameF = new JTextField(12);
        JComboBox<String> typeC = new JComboBox<>(Court.TYPES);
        JTextField priceF = new JTextField(6);
        JButton add = new JButton("Add Court");
        add.addActionListener(e -> {
            try {
                manager.addCourt((String) typeC.getSelectedItem(), nameF.getText(),
                        Double.parseDouble(priceF.getText().trim()));
                nameF.setText(""); priceF.setText("");
                refreshCourts();
            } catch (NumberFormatException ex) {
                error("Price must be a number");
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });
        JPanel form = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        form.add(new JLabel("Name:")); form.add(nameF);
        form.add(new JLabel("Type:")); form.add(typeC);
        form.add(new JLabel("Price / hour:")); form.add(priceF);
        form.add(add);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }
    // ---------------- New booking tab ----------------
    private JPanel buildBookingTab() {
        courtCombo = new JComboBox<>();
        JTextField nameF = new JTextField(15);
        JTextField phoneF = new JTextField(15);
        JTextField dateF = new JTextField(LocalDate.now().toString(), 10);
        JComboBox<String> startC = new JComboBox<>(timeSlots());
        JComboBox<String> endC = new JComboBox<>(timeSlots());
        startC.setSelectedItem("18:00");
        endC.setSelectedItem("19:00");
        priceLabel = new JLabel(" ");
        Runnable updatePrice = () -> {
            try {
                LocalTime s = LocalTime.parse((String) startC.getSelectedItem());
                LocalTime e = LocalTime.parse((String) endC.getSelectedItem());
                Court c = (Court) courtCombo.getSelectedItem();
                if (c != null && e.isAfter(s)) {
                    double h = java.time.Duration.between(s, e).toMinutes() / 60.0;
                    priceLabel.setText("Price: " + c.calculatePrice(h) + " EGP");
                } else priceLabel.setText(" ");
            } catch (Exception ignored) { }
        };
        startC.addActionListener(e -> updatePrice.run());
        endC.addActionListener(e -> updatePrice.run());
        courtCombo.addActionListener(e -> updatePrice.run());
        JButton book = new JButton("Confirm Booking");
        book.addActionListener(e -> {
            try {
                LocalDate d = LocalDate.parse(dateF.getText().trim());
                Booking b = manager.book((Court) courtCombo.getSelectedItem(),
                        nameF.getText(), phoneF.getText(), d,
                        LocalTime.parse((String) startC.getSelectedItem()),
                        LocalTime.parse((String) endC.getSelectedItem()));
                JOptionPane.showMessageDialog(this,
                        "Booking confirmed\nPrice: " + b.getPrice() + " EGP");
                nameF.setText(""); phoneF.setText("");
                dayField.setText(d.toString());
                refreshBookings();
            } catch (DateTimeParseException ex) {
                error("Date must be in the format yyyy-MM-dd, e.g. 2026-12-20");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error(ex.getMessage());
            } catch (Exception ex) {
                error("Error: " + ex.getMessage());
            }
        });
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        String[] labels = {"Court:", "Customer name:", "Phone:", "Date (yyyy-MM-dd):", "From:", "To:"};
        JComponent[] fields = {courtCombo, nameF, phoneF, dateF, startC, endC};
        for (int i = 0; i < labels.length; i++) {
            g.gridy = i; g.gridx = 0; p.add(new JLabel(labels[i]), g);
            g.gridx = 1; p.add(fields[i], g);
        }
        g.gridy = labels.length; g.gridx = 1; p.add(priceLabel, g);
        g.gridy++; p.add(book, g);
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrap.add(p);
        return wrap;
    }
    private static String[] timeSlots() {
        String[] t = new String[32];
        for (int i = 0; i < 32; i++) {
            int mins = 8 * 60 + i * 30;   // from 08:00 to 23:30
            t[i] = String.format("%02d:%02d", mins / 60, mins % 60);
        }
        return t;
    }
    // ---------------- Today's bookings tab ----------------
    private JPanel buildTodayTab() {
        bookingsModel = model("#", "Court", "Customer", "Phone", "From", "To", "Price");
        JTable table = new JTable(bookingsModel);
        dayField = new JTextField(LocalDate.now().toString(), 10);
        JButton show = new JButton("Show");
        show.addActionListener(e -> refreshBookings());
        JButton cancel = new JButton("Cancel Selected Booking");
        cancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { error("Select a booking first"); return; }
            int id = (int) bookingsModel.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this booking?",
                    "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { manager.cancel(id); refreshBookings(); }
                catch (Exception ex) { error(ex.getMessage()); }
            }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        top.add(new JLabel("Date:")); top.add(dayField); top.add(show); top.add(cancel);
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }
    // ---------------- Refresh tables ----------------
    private void refreshCourts() {
        courtsModel.setRowCount(0);
        courtCombo.removeAllItems();
        for (Court c : manager.getCourts()) {
            courtsModel.addRow(new Object[]{c.getId(), c.getName(), c.getType(), c.getPricePerHour()});
            courtCombo.addItem(c);
        }
    }
    private void refreshBookings() {
        bookingsModel.setRowCount(0);
        try {
            LocalDate d = LocalDate.parse(dayField.getText().trim());
            for (Booking b : manager.getBookingsByDate(d))
                bookingsModel.addRow(new Object[]{b.getId(), b.getCourt().getName(),
                        b.getCustomerName(), b.getPhone(), b.getStart(), b.getEnd(), b.getPrice()});
        } catch (DateTimeParseException ex) {
            error("Date must be in the format yyyy-MM-dd");
        }
    }
    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    // ---------------- Entry point ----------------
    public static void main(String[] args) {
        try {
            DataStorage storage = new AccessStorage("courts.accdb");   // or new FileStorage("data.txt")
            Runtime.getRuntime().addShutdownHook(new Thread(storage::close));
            BookingManager manager = new BookingManager(storage);
            if (manager.getCourts().isEmpty()) {          // sample data on first run
                manager.addCourt("Football", "Court 1", 300);
                manager.addCourt("Padel", "Court 2", 250);
                manager.addCourt("Tennis", "Court 3", 200);
            }
            SwingUtilities.invokeLater(() -> new MainFrame(manager).setVisible(true));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Could not open the database:\n" + ex.getMessage()
                    + "\n\nMake sure the UCanAccess library is added to the project.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
