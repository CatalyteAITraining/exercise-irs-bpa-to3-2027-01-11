package rooms;

import java.math.BigDecimal;

/** One room, with the bookings of last month: how many, and how many hours together. */
public record Room(int roomId, String name, int seats, int bookings, BigDecimal hours) {
}
