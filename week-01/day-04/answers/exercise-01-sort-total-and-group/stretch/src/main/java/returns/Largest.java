package returns;

/** The largest item of a list, and how many items it was picked from. */
public record Largest<T>(T value, int outOf) {
}
