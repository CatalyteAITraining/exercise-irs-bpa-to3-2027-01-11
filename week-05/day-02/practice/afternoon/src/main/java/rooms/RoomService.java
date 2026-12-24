package rooms;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

/** Reads the rooms, and works out how long a booking lasts. */
@Service
public class RoomService {

    private final JdbcClient jdbc;

    public RoomService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Room> all() {
        return jdbc.sql("SELECT room_id, name, seats, bookings, hours FROM room ORDER BY room_id").query(Room.class).list();
    }

    public BigDecimal averageHours(int roomId) {
        Room room = jdbc.sql("SELECT room_id, name, seats, bookings, hours FROM room WHERE room_id = :roomId")
                .param("roomId", roomId).query(Room.class).single();
        return hoursPerBooking(room);
    }

    private static BigDecimal hoursPerBooking(Room room) {
        BigDecimal bookings = BigDecimal.valueOf(room.bookings());
        return room.hours().divide(bookings, 2, RoundingMode.HALF_UP);
    }
}
