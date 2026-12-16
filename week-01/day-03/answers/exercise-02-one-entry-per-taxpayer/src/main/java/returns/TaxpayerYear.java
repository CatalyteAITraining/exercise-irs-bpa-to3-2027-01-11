package returns;

/** The map's key: one taxpayer in one tax year. */
public record TaxpayerYear(String taxpayerId, int taxYear) {
    public TaxpayerYear {
        if (taxpayerId == null) {
            throw new IllegalArgumentException("taxpayer id is required");
        }
    }
}
