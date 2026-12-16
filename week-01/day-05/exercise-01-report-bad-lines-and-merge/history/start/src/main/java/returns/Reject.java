package returns;

/** A line the batch could not read: its number in the file, counted from 1, and the reason. */
public record Reject(int lineNumber, String reason) {
}
