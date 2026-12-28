import java.util.List;
public interface DataStorage {
    void addCourt(Court court) throws Exception;
    List<Court> loadCourts() throws Exception;

    void addBooking(Booking booking) throws Exception;
    void deleteBooking(int bookingId) throws Exception;
    List<Booking> loadBookings(List<Court> courts) throws Exception;

    /** Optional: close the connection on exit */
    default void close() { }
}
