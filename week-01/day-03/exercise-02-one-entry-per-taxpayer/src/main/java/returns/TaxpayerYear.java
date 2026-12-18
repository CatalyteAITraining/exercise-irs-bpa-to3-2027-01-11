package returns;

/** The map's key: one taxpayer in one tax year. */
public final class TaxpayerYear {
    private final String taxpayerId;
    private final int taxYear;

    /** Makes a key. A key with no taxpayer id is refused. */
    public TaxpayerYear(String taxpayerId, int taxYear) {
        if (taxpayerId == null) {
            throw new IllegalArgumentException("taxpayer id is required");
        }
        this.taxpayerId = taxpayerId;
        this.taxYear = taxYear;
    }

    // Read with no get, as a record names them, so step 3's record keeps these two names.
    public String taxpayerId() { return taxpayerId; }
    public int taxYear() { return taxYear; }
}
