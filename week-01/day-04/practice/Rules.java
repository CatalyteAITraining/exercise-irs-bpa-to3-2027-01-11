/** Today's business rules. Every rule is invented. */
final class Rules {
    // Invented rule: a return whose income is under the filing threshold owes nothing.
    static void underThresholdOwesNothing(TaxReturn r) {
        if (r.income().compareTo(Sample.THRESHOLD) < 0 && r.balanceDue().signum() > 0) {
            throw new InvalidReturnException(r.id(), "under-threshold-owes-nothing",
                                             r.balanceDue());
        }
    }

    static void check(TaxReturn r) {
        underThresholdOwesNothing(r);
    }
}
