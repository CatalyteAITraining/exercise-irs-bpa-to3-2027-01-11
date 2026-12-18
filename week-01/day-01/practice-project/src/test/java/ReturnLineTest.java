import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ReturnLineTest {

    @Test
    void line_holdsTheCaseNumber() {
        assertTrue(ReturnLine.line().contains("SYN-0042"));
    }
}
