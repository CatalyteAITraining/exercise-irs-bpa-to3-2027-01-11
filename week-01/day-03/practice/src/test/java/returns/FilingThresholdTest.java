package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FilingThresholdTest {
    @ParameterizedTest(name = "{index}: income {0} -> must file {1}")
    @CsvSource({
        "0.00,     false",
        "4000.00,  false",
        "9249.99,  false",
        "9250.00,  true",
        "9250.01,  true",
        "62000.00, true"
    })
    void decidesWhetherAReturnMustBeFiled(BigDecimal totalIncome, boolean expected) {
        assertEquals(expected, FilingThreshold.mustFile(totalIncome));
    }
}
