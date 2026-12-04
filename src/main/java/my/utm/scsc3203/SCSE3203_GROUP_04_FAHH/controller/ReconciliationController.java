package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.ReconciliationService;

/** M7: Finance Officer reconciliation and unclaimed-funds analytics. */
@Controller
@RequestMapping("/finance/reconciliation")
public class ReconciliationController {
    private final ReconciliationService service;
    public ReconciliationController(ReconciliationService service) { this.service = service; }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("active", "fin-reconciliation");
        model.addAttribute("summary", service.summary());
        model.addAttribute("aging", service.aging().values());
        model.addAttribute("recentExceptions", service.exceptions(8));
        model.addAttribute("unclaimedTotal", service.unclaimedTotalText());
        model.addAttribute("recordCount", service.transactionCount());
        return "finance/reconciliation";
    }

    @GetMapping("/transactions")
    public String transactions(@RequestParam(defaultValue="ALL") String status,
                               @RequestParam(defaultValue="") String q, Model model) {
        model.addAttribute("active", "fin-recon-transactions");
        model.addAttribute("status", service.safeStatus(status));
        model.addAttribute("q", q);
        model.addAttribute("rows", service.searchTransactions(status, q, 100));
        model.addAttribute("totalRows", service.searchCount(status, q));
        model.addAttribute("statusCounts", service.statusCounts());
        return "finance/reconciliation-transactions";
    }

    @GetMapping("/unclaimed")
    public String unclaimed(@RequestParam(defaultValue="ALL") String age, Model model) {
        model.addAttribute("active", "fin-unclaimed");
        model.addAttribute("age", service.safeAge(age));
        model.addAttribute("rows", service.unclaimed(age));
        model.addAttribute("aging", service.aging().values());
        model.addAttribute("total", service.unclaimedTotalText());
        return "finance/unclaimed-funds";
    }

    /** Simulates a batch reconciliation run over the seeded eWallet and bank-statement feeds. */
    @PostMapping("/run")
    public String run(RedirectAttributes ra) {
        ReconciliationService.RunResult result = service.runReconciliation();
        ra.addFlashAttribute("success", "Batch completed: " + result.processed()
                + " records checked, " + result.matched() + " matched and "
                + result.exceptions() + " exceptions require review.");
        return "redirect:/finance/reconciliation";
    }

    /** Download a CSV audit extract; demo data only, not an official regulatory filing. */
    @GetMapping("/export")
    public ResponseEntity<byte[]> export() {
        byte[] csv = service.exportCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=etiqa-reconciliation-audit.csv")
                .contentType(new MediaType("text", "csv"))
                .body(csv);
    }
}
