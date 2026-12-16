package returns;

import java.io.IOException;
import java.io.LineNumberReader;
import java.util.ArrayList;
import java.util.List;

/** Reads a batch of return lines and reports what it read. */
public final class BatchReport {

    private BatchReport() {
    }

    /** Reads every line of in, in order. */
    public static BatchResult run(LineNumberReader in) throws IOException, BadLineException {
        List<TaxReturn> accepted = new ArrayList<>();
        List<Reject> rejects = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null) {
            try {
                accepted.add(ReturnFile.fromLine(line));
            } catch (BadLineException e) {
                rejects.add(new Reject(in.getLineNumber(), e.getMessage()));
            }
        }
        return new BatchResult(accepted, rejects);
    }
}
