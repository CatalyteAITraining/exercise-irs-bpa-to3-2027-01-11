package returns;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** The 20 returns of the exercise and the due date. The course made up every name, amount and date. */
public final class GivenReturns {

    /** The due date. A return received after it is late; a return received on it is on time. */
    public static final LocalDate DUE = LocalDate.of(2027, 5, 3);

    private GivenReturns() {
    }

    /** The 20 returns, in the order they arrived. The list cannot be changed. */
    public static List<TaxReturn> all() {
        return List.of(
            r("R-2001", "Morgan Hale",    FilingStatus.S, "52400.00",  "1875.00", "2027-04-21"),
            r("R-2002", "Jordan Reyes",   FilingStatus.J, "88100.00",  "0.00",    "2027-04-30"),
            r("R-2003", "Quinn Abbott",   FilingStatus.H, "31750.00",  "640.25",  "2027-05-11"),
            r("R-2004", "Riley Chen",     FilingStatus.J, "104300.00", "2210.00", "2027-05-03"),
            r("R-2005", "Taylor Brooks",  FilingStatus.S, "27900.00",  "0.00",    "2027-05-14"),
            r("R-2006", "Casey Nolan",    FilingStatus.J, "67250.00",  "1875.00", "2027-05-07"),
            r("R-2007", "Avery Grant",    FilingStatus.S, "15600.00",  "310.40",  "2027-04-09"),
            r("R-2008", "Parker Doyle",   FilingStatus.J, "142800.00", "4980.75", "2027-05-19"),
            r("R-2009", "Emerson Vale",   FilingStatus.H, "22400.00",  "0.00",    "2027-04-26"),
            r("R-2010", "Skyler Ruiz",    FilingStatus.S, "49300.00",  "1875.00", "2027-05-05"),
            r("R-2011", "Drew Holloway",  FilingStatus.J, "73900.00",  "0.00",    "2027-05-21"),
            r("R-2012", "Rowan Ellis",    FilingStatus.H, "58200.00",  "2950.00", "2027-04-15"),
            r("R-2013", "Logan Price",    FilingStatus.S, "9400.00",   "0.00",    "2027-05-02"),
            r("R-2014", "Harper Quist",   FilingStatus.J, "96600.00",  "2950.00", "2027-05-09"),
            r("R-2015", "Blair Kemp",     FilingStatus.S, "38800.00",  "455.60",  "2027-05-26"),
            r("R-2016", "Sage Whitford",  FilingStatus.H, "44100.00",  "1120.00", "2027-05-04"),
            r("R-2017", "Ellis Monroe",   FilingStatus.J, "59700.00",  "780.00",  "2027-04-18"),
            r("R-2018", "Jamie Okafor",   FilingStatus.S, "21300.00",  "0.00",    "2027-04-29"),
            r("R-2019", "Robin Castell",  FilingStatus.J, "81500.00",  "1120.00", "2027-05-12"),
            r("R-2020", "Alex Mercer",    FilingStatus.H, "12900.00",  "95.00",   "2027-05-30"));
    }

    private static TaxReturn r(String id, String name, FilingStatus status,
                               String income, String due, String received) {
        return new TaxReturn(id, name, status, new BigDecimal(income),
                             new BigDecimal(due), LocalDate.parse(received));
    }
}
