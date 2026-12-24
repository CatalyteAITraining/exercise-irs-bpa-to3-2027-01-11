package rooms;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Answers as openapi.yaml says. */
@RestController
public class RoomController {

    public record RoomList(int count, List<Room> rooms) {
    }

    /** How long a booking of this room lasts, on average. */
    public record Average(int roomId, BigDecimal hours) {
    }

    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

    @GetMapping("/api/rooms")
    RoomList list(@RequestParam int office) {
        List<Room> rooms = office == 1 ? service.all() : List.of();
        return new RoomList(rooms.size(), rooms);
    }

    @GetMapping("/api/rooms/{roomId}/average")
    Average average(@PathVariable int roomId) {
        return new Average(roomId, service.averageHours(roomId));
    }
}
