public class Closing {
    /** Stands in for a file: it prints when it opens and when it closes. */
    record Resource(String name) implements AutoCloseable {
        Resource {
            System.out.println("open " + name);
        }

        @Override
        public void close() {
            System.out.println("close " + name);
        }
    }

    public static void main(String[] args) {
        try (Resource input = new Resource("input");
             Resource report = new Resource("report")) {
            System.out.println("working");
            throw new IllegalArgumentException("bad line 3");
        } catch (IllegalArgumentException e) {
            System.out.println("caught: " + e.getMessage());
        }
    }
}
