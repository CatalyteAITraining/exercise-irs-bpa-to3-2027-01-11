package returns;

/** A return as another system reads it in JSON: every value is text, so money keeps every digit. */
public record ReturnJson(String id, String status, String balanceDue, String received) {

    public static ReturnJson of(TaxReturn r) {
        return new ReturnJson(r.id(), r.status().name(),
                r.balanceDue().toPlainString(), r.received().toString());
    }
}
