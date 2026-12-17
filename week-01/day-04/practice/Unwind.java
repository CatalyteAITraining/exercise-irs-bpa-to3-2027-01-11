public class Unwind {
    static void process(TaxReturn r) {
        Rules.check(r);
    }

    public static void main(String[] args) {
        TaxReturn r = Sample.broken();
        process(r);
        System.out.println("processed");
    }
}
