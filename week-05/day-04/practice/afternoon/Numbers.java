import java.math.BigDecimal;
import java.math.RoundingMode;

/** Tries a few numbers. In this folder: java Numbers.java */
public class Numbers {

    public static void main(String[] args) {
        BigDecimal raw = new BigDecimal("101").multiply(new BigDecimal("0.085"));
        System.out.println(raw);
        // Your lines go here.
    }
}
