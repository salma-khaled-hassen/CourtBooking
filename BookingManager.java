import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
public class BookingManager {
    private final List<Court> courts = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private final DataStorage storage;
    public BookingManager(DataStorage storage) throws Exception {
        this.storage = storage;
        courts.addAll(storage.loadCourts());
        bookings.addAll(storage.loadBookings(courts));
    }
    public List<Court> getCourts() { return Collections.unmodifiableList(courts); }
    public Court addCourt(String type, String name, double price) throws Exception {
        int id = courts.stream().mapToInt(Court::getId).max().orElse(0) + 1;
        Court c = Court.create(type, id, name, price);
        storage.addCourt(c);          // save to the database first
        courts.add(c);
        return c;
    }
    public Booking book(Court court, String customer, String phone,
                        LocalDate date, LocalTime start, LocalTime end) throws Exception {
        if (court == null) throw new IllegalArgumentException("Select a court");
        if (customer == null || customer.isBlank()) throw new IllegalArgumentException("Customer name is required");
        if (!end.isAfter(start)) throw new IllegalArgumentException("End time must be after start time");
        for (Booking b : bookings)
            if (b.conflictsWith(court, date, start, end))
                throw new IllegalStateException("Conflicts with a booking by " + b.getCustomerName()
                        + " (" + b.getStart() + " - " + b.getEnd() + ")");
        int id = bookings.stream().mapToInt(Booking::getId).max().orElse(0) + 1;
        Booking b = new Booking(id, court, customer, phone, date, start, end);
        storage.addBooking(b);
        bookings.add(b);
        return b;
    }
    public boolean cancel(int bookingId) throws Exception {
        boolean exists = bookings.stream().anyMatch(b -> b.getId() == bookingId);
        if (exists) {
            storage.deleteBooking(bookingId);
            bookings.removeIf(b -> b.getId() == bookingId);
        }
        return exists;
    }
    public List<Booking> getBookingsByDate(LocalDate date) {
        return bookings.stream()
                .filter(b -> b.getDate().equals(date))
                .sorted(Comparator.comparing(Booking::getStart))
                .collect(Collectors.toList());
    }
}
