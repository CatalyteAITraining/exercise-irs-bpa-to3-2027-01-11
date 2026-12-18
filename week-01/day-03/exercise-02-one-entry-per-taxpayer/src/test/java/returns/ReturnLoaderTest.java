package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ReturnLoaderTest {

    @Test
    void byTaxpayer_putsSevenReturnsOnSixEntries() {
        Map<TaxpayerYear, TaxReturn> byTaxpayer = ReturnLoader.byTaxpayer(GivenReturns.all());

        assertEquals(6, byTaxpayer.size(), "TP-0104 filed twice for 2026, so 7 returns make 6 entries");
    }

    @Test
    void byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear() {
        Map<TaxpayerYear, TaxReturn> byTaxpayer = ReturnLoader.byTaxpayer(GivenReturns.all());

        TaxReturn found = byTaxpayer.get(new TaxpayerYear("TP-0104", 2026));

        assertNotNull(found, "a lookup with a new key for TP-0104, 2026 found no entry");
        assertEquals("R-2007", found.getReturnId());
    }
}
