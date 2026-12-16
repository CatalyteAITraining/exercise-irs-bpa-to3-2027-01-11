package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TaxReturnTest {

    @Test
    void taxableIncome_subtractsEachStatusDeduction() {
        TaxReturn single = new TaxReturn("R-T1", "TP-T1", 2026, "S", new BigDecimal("48250.00"));
        TaxReturn joint = new TaxReturn("R-T2", "TP-T2", 2026, "J", new BigDecimal("91400.00"));
        TaxReturn head = new TaxReturn("R-T3", "TP-T3", 2026, "H", new BigDecimal("36800.00"));

        assertEquals(0, single.taxableIncome().compareTo(new BigDecimal("38250.00")), "S: " + single.taxableIncome());
        assertEquals(0, joint.taxableIncome().compareTo(new BigDecimal("71400.00")), "J: " + joint.taxableIncome());
        assertEquals(0, head.taxableIncome().compareTo(new BigDecimal("21800.00")), "H: " + head.taxableIncome());
    }

    @Test
    void taxableIncome_isZeroWhenTheDeductionIsMoreThanTheIncome() {
        TaxReturn joint = new TaxReturn("R-T4", "TP-T4", 2026, "J", new BigDecimal("18750.00"));

        assertEquals(0, joint.taxableIncome().compareTo(BigDecimal.ZERO), "J: " + joint.taxableIncome());
    }
}
