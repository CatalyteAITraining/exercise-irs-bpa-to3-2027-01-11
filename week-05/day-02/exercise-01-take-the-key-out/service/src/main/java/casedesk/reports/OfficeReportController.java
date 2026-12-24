package casedesk.reports;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OfficeReportController {

    private final OfficeReport report;

    public OfficeReportController(OfficeReport report) {
        this.report = report;
    }

    @GetMapping("/api/reports/open-cases-by-office")
    public List<OfficeRow> openCasesByOffice() {
        return report.openCasesByOffice();
    }
}
