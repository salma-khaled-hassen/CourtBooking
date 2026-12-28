import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
public class Booking {
    private final int id;
    private final Court court;
    private final String customerName;
    private final String phone;
    private final LocalDate date;
    private final LocalTime start;
    private final LocalTime end;
    public Booking(int id, Court court, String customerName, String phone,
                   LocalDate date, LocalTime start, LocalTime end) {
        this.id = id;
        this.court = court;
        this.customerName = customerName.trim().replace("|", "-");
        this.phone = phone.trim().replace("|", "-");
        this.date = date;
        this.start = start;
        this.end = end;
    }
    public int getId() { return id; }
    public Court getCourt() { return court; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public LocalDate getDate() { return date; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public double getHours() { return Duration.between(start, end).toMinutes() / 60.0; }
    /** Polymorphism: the price depends on the court type */
    public double getPrice() { return court.calculatePrice(getHours()); }
    /** Conflict check: same court + same day + overlapping time ranges */
    public boolean conflictsWith(Court c, LocalDate d, LocalTime s, LocalTime e) {
        return court.getId() == c.getId() && date.equals(d)
                && start.isBefore(e) && s.isBefore(end);
    }
}
