package casedesk.plans;

/** What the routine decided. The codes are PL-STATUS-CD's, from CDPLNREC. */
public enum PlanStatus {
    PLAN_MADE("00"),
    NO_BALANCE("10"),
    PAY_IN_FULL("20");

    private final String code;

    PlanStatus(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
