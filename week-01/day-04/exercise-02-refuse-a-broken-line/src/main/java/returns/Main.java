package returns;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Reads the given return file and prints what it read. */
public class Main {

    /** Prints the count of returns read from returns.txt, and the first one. */
    public static void main(String[] args) throws IOException {
        Path file = Path.of("src", "main", "resources", "returns.txt");
        List<TaxReturn> returns = ReturnFile.read(file);
        System.out.println("Returns read: " + returns.size());
        if (returns.isEmpty()) {
            System.out.println("First: none");
        } else {
            TaxReturn first = returns.get(0);
            System.out.println("First: " + first.id() + " " + first.name() + ", income " + first.income()
                    + ", balance due " + first.balanceDue());
        }
    }
}
