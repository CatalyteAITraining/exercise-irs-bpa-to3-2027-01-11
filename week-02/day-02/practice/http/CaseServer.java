import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A small stand-in for the case service, for the trainer's demos: java CaseServer.java
 * It listens on port 8080 of this computer. It knows one case, 1042, and answers only requests about that case:
 * to any other it says so in its own terminal, and sends nothing back. Its rows are in memory, where a real service has a database.
 * It holds one class for each layer. Each class calls only the one below it.
 */
public class CaseServer {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        CaseController controller = new CaseController(new CaseService(new CaseRepository()));
        server.createContext("/", controller::handle);
        server.start();
        System.out.println("Listening on http://localhost:" + port + " (stop with Ctrl+C)");
    }

    record TaxCase(int id, String status, String balanceDue) {}

    record Answer(int status, String json) {}

    static class CaseClosed extends RuntimeException {}

    /** Reads the request, checks its form, calls the service, and writes the response. */
    static class CaseController {
        private static final Pattern CASE = Pattern.compile("/cases/(1042)");
        private static final Pattern PAYMENTS = Pattern.compile("/cases/(1042)/payments");
        private static final Pattern AMOUNT = Pattern.compile("\\{\\s*\"amount\"\\s*:\\s*\"(\\d{1,10}\\.\\d{2})\"\\s*}");
        private final CaseService service;

        CaseController(CaseService service) {
            this.service = service;
        }

        void handle(HttpExchange exchange) throws IOException {
            Answer answer;
            try {
                answer = answer(exchange);
            } catch (CaseClosed e) {
                answer = new Answer(409, "{\"error\": \"the case is closed\"}");
            }
            if (answer == null) {
                System.out.println("This practice server answers only GET /cases/1042 and POST /cases/1042/payments.");
                exchange.close();
                return;
            }
            byte[] body = answer.json().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(answer.status(), body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        }

        private Answer answer(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Matcher one = CASE.matcher(path);
            if (method.equals("GET") && one.matches()) {
                TaxCase found = service.find(Integer.parseInt(one.group(1)));
                return new Answer(200, "{\"caseId\": " + found.id() + ", \"status\": \"" + found.status()
                        + "\", \"balanceDue\": \"" + found.balanceDue() + "\"}");
            }
            Matcher payments = PAYMENTS.matcher(path);
            if (method.equals("POST") && payments.matches()) {
                Matcher amount = AMOUNT.matcher(body.strip());
                if (!amount.matches()) {
                    return new Answer(400, "{\"error\": \"amount is not a number with two decimal places\"}");
                }
                int id = service.pay(Integer.parseInt(payments.group(1)), new BigDecimal(amount.group(1)));
                return new Answer(201, "{\"paymentId\": " + id + ", \"amount\": \"" + amount.group(1) + "\"}");
            }
            return null;
        }
    }

    /** Decides, by the desk's rules. It knows nothing about HTTP or SQL. */
    static class CaseService {
        private final CaseRepository repository;

        CaseService(CaseRepository repository) {
            this.repository = repository;
        }

        TaxCase find(int caseId) {
            return repository.findCase(caseId);
        }

        int pay(int caseId, BigDecimal amount) {
            if (find(caseId).status().equals("closed")) {
                throw new CaseClosed();
            }
            return repository.savePayment(amount);
        }
    }

    /** Fetches and stores rows, and decides nothing. In a real service, the SQL is here. */
    static class CaseRepository {
        private final Map<Integer, TaxCase> cases = Map.of(1042, new TaxCase(1042, "open", "1250.00"));
        private final List<BigDecimal> payments = new ArrayList<>();

        TaxCase findCase(int caseId) {
            return cases.get(caseId);
        }

        synchronized int savePayment(BigDecimal amount) {
            payments.add(amount);
            return payments.size();
        }
    }
}
