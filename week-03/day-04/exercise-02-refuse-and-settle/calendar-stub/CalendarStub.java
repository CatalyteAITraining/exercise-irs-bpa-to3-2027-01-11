import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.Executors;

/**
 * A small stand-in for the calendar service: java CalendarStub.java
 * It listens on port 8090 of this computer. It knows weekends and one legal holiday, 2023-04-17.
 * It holds no date in 2031, and says nothing for 10 seconds when asked for 2020-04-15.
 */
public class CalendarStub {

    private static final LocalDate HOLIDAY = LocalDate.parse("2023-04-17");
    private static final LocalDate SILENT = LocalDate.parse("2020-04-15");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8090), 0);
        // More than one thread, so that a silent answer does not hold up the next question.
        server.setExecutor(Executors.newCachedThreadPool());
        server.createContext("/days/", CalendarStub::answer);
        server.start();
        System.out.println("The calendar stub listens on http://localhost:8090 (stop with Ctrl+C)");
    }

    private static void answer(HttpExchange exchange) throws IOException {
        String asked = exchange.getRequestURI().getPath().substring("/days/".length());
        System.out.println("Asked for " + asked);
        try {
            LocalDate date = LocalDate.parse(asked);
            if (date.equals(SILENT)) {
                waitTenSeconds();
            }
            if (date.getYear() == 2031) {
                send(exchange, 404, "application/problem+json", """
                        {"title": "Not Found", "status": 404, "detail": "The calendar does not hold 2031.", "code": "YEAR_NOT_HELD"}""");
                return;
            }
            LocalDate next = nextBusinessDay(date);
            send(exchange, 200, "application/json", "{\"date\": \"" + date + "\", \"businessDay\": " + next.equals(date)
                    + ", \"nextBusinessDay\": \"" + next + "\"}");
        } catch (DateTimeParseException e) {
            send(exchange, 400, "application/problem+json", """
                    {"title": "Bad Request", "status": 400, "detail": "Ask for a date such as 2026-04-15.", "code": "NOT_A_DATE"}""");
        }
    }

    private static LocalDate nextBusinessDay(LocalDate date) {
        LocalDate day = date;
        while (day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY || day.equals(HOLIDAY)) {
            day = day.plusDays(1);
        }
        return day;
    }

    private static void waitTenSeconds() {
        try {
            Thread.sleep(10_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void send(HttpExchange exchange, int status, String type, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
