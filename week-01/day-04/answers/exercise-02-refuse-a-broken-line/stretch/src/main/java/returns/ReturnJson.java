package returns;

/**
 * One return shaped for JSON: every part a string, so money keeps its exact digits.
 *
 * @param id the return's id
 * @param name the filer's name
 * @param status S, J or H
 * @param income the income, as plain digits
 * @param balanceDue the balance due, as plain digits
 * @param received the date received, as yyyy-mm-dd
 */
public record ReturnJson(String id, String name, String status, String income, String balanceDue, String received) {

    /**
     * Makes the JSON shape of one return.
     *
     * @param r the return
     * @return its JSON shape
     */
    public static ReturnJson of(TaxReturn r) {
        return new ReturnJson(r.id(), r.name(), r.status().name(), r.income().toPlainString(),
                r.balanceDue().toPlainString(), r.received().toString());
    }
}
