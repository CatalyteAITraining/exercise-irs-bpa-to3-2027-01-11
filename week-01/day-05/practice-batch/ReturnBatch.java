package returns;

import java.io.IOException;
import java.io.LineNumberReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

enum FilingStatus { S, J, H }

record TaxReturn(String id, String name, FilingStatus status,
                 BigDecimal income, BigDecimal balanceDue, LocalDate received) {
    TaxReturn {
        if (id.isBlank()) throw new IllegalArgumentException("id is blank");
    }
}

class BadLineException extends Exception {
    BadLineException(String reason) { super(reason); }
    BadLineException(String reason, Throwable cause) { super(reason, cause); }
}

record BatchResult(int linesRead, List<TaxReturn> accepted, List<String> rejected) { }

class ReturnBatch {

    static TaxReturn fromLine(String line) throws BadLineException {
        String[] f = line.split("\\|", -1);         // with -1, "a|b||" gives 4 fields, not 2
        if (f.length != 6) {
            throw new BadLineException("expected 6 fields, found " + f.length);
        }
        BigDecimal income = amount("income", f[3]);
        BigDecimal balanceDue = amount("balanceDue", f[4]);
        LocalDate received = date("received", f[5]);
        try {
            return new TaxReturn(f[0], f[1], FilingStatus.valueOf(f[2]), income, balanceDue, received);
        } catch (IllegalArgumentException e) {      // an unknown status, or a blank id
            throw new BadLineException(e.getMessage(), e);
        }
    }

    private static BigDecimal amount(String field, String text) throws BadLineException {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new BadLineException(field + " is not an amount: '" + text + "'", e);
        }
    }

    private static LocalDate date(String field, String text) throws BadLineException {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new BadLineException(field + " is not a date: '" + text + "'", e);
        }
    }

    static BatchResult read(LineNumberReader in) throws IOException {
        List<TaxReturn> accepted = new ArrayList<>();
        List<String> rejected = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null) {
            try {
                accepted.add(fromLine(line));
            } catch (BadLineException e) {
                rejected.add("line " + in.getLineNumber() + ": " + e.getMessage());
            }
        }
        return new BatchResult(in.getLineNumber(), accepted, rejected);
    }

    public static void main(String[] args) throws IOException {
        try (var in = new LineNumberReader(Files.newBufferedReader(Path.of("returns.txt")))) {
            BatchResult result = read(in);
            Files.write(Path.of("rejects.txt"), result.rejected());
            System.out.println("read " + result.linesRead()
                    + ", accepted " + result.accepted().size()
                    + ", rejected " + result.rejected().size());
        }
    }
}
