/**
 * The old penalty calculation, written with double and int. All returns and amounts are made up.
 *
 * Run it in the exercise folder: java src/main/java/PenaltyByDouble.java
 *
 * It prints the late penalty of each of the five lines of text below. You do not change this file.
 */
public class PenaltyByDouble {

    public static void main(String[] args) {
        // One line of text for each case: filer, filing-status code, tax, payments, days late.
        String[] lines = {
            "SYN-0043;J;1900.00;2150.00;45",
            "SYN-0042;S;6584.25;5350.00;29",
            "SYN-0042;S;6584.25;5350.00;30",
            "SYN-0042;S;6584.25;5350.00;45",
            "SYN-0042;S;6584.25;5350.00;75",
        };
        for (int i = 0; i < lines.length; i++) {
            // split(";") cuts the line at each ; and gives the parts as an array of Strings.
            String[] field = lines[i].split(";");
            // Double.parseDouble and Integer.parseInt turn a part's text into a number.
            double tax = Double.parseDouble(field[2]);
            double payments = Double.parseDouble(field[3]);
            int daysLate = Integer.parseInt(field[4]);

            double owed = tax - payments;
            int periods = daysLate / 30;
            double penalty = owed * 0.02 * periods;
            // Math.round gives the nearest whole number, and takes a value exactly halfway up.
            penalty = Math.round(penalty * 100) / 100.0;

            System.out.println("Case " + (i + 1) + ", " + field[0] + ", " + daysLate + " days late: penalty " + penalty);
        }
    }
}
