package returns;

/** A key for wages: an employer and a tax year. It has equals, but no hashCode yet. */
public final class EmployerYear {
    private final String employerId;
    private final int taxYear;

    public EmployerYear(String employerId, int taxYear) {
        if (employerId == null) {
            throw new IllegalArgumentException("employer id is required");
        }
        this.employerId = employerId;
        this.taxYear = taxYear;
    }

    @Override
    public boolean equals(Object that) {
        if (!(that instanceof EmployerYear)) {
            return false;
        }
        EmployerYear other = (EmployerYear) that;
        return employerId.equals(other.employerId) && taxYear == other.taxYear;
    }
}
