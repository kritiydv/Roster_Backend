package RosterApp.Controller;

import RosterApp.DTO.RosterView;
import RosterApp.DTO.CreateMonthlyRosterRequest;
import RosterApp.Service.RosterService;
import RosterApp.Service.ExcelExportService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rosters")
public class RosterController {

    private final RosterService rosterService;
    private final ExcelExportService excelExportService;

    public RosterController(RosterService rosterService,
                            ExcelExportService excelExportService) {
        this.rosterService = rosterService;
        this.excelExportService = excelExportService;
    }

    // ---------------- CREATE MONTHLY ROSTER ----------------
    @PostMapping("/create-monthly")
    public RosterView createMonthlyRoster(@RequestBody CreateMonthlyRosterRequest request) {
        return rosterService.createMonthlyRoster(request);
    }

    // ---------------- GET MONTHLY ROSTER ----------------
    @GetMapping("/monthly")
    public RosterView getMonthlyRoster(
            @RequestParam Integer year,
            @RequestParam Integer month
    ) {
        return rosterService.getMonthlyRoster(year, month);
    }

    // ---------------- EXPORT MONTHLY ROSTER ----------------
    @GetMapping("/export-monthly")
    public ResponseEntity<byte[]> exportMonthlyRoster(
            @RequestParam Integer year,
            @RequestParam Integer month
    ) {
        byte[] data = excelExportService.exportMonthly(year, month);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=roster-" + year + "-" + month + ".xlsx")
                .body(data);
    }
}
