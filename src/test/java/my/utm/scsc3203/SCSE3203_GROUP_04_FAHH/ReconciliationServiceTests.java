package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.ReconciliationService;

class ReconciliationServiceTests {
    @Test
    void seedsThreeThousandReconciliationRows() {
        ReconciliationService service = new ReconciliationService();
        assertEquals(3000, service.transactionCount());
        assertEquals(3000, service.summary().total());
    }

    @Test
    void createsMatchedAndExceptionOutcomes() {
        ReconciliationService service = new ReconciliationService();
        assertTrue(service.summary().matched() > 0);
        assertTrue(service.summary().exceptions() > 0);
        assertEquals(3000, service.summary().matched() + service.summary().exceptions());
    }

    @Test
    void agingBucketsCoverAllUnclaimedFundRecords() {
        ReconciliationService service = new ReconciliationService();
        int count = service.aging().values().stream().mapToInt(ReconciliationService.AgingBucket::getCount).sum();
        assertEquals(180, count);
    }

    @Test
    void csvExportContainsAuditColumnsAndRows() {
        ReconciliationService service = new ReconciliationService();
        String csv = service.exportCsv();
        assertTrue(csv.startsWith("eWallet Reference,Bank Reference,Customer"));
        assertTrue(csv.contains("MISSING_BANK"));
        assertTrue(csv.split("\\n").length > 3000);
    }

    @Test
    void rerunningBatchDoesNotDuplicateRows() {
        ReconciliationService service = new ReconciliationService();
        var result = service.runReconciliation();
        assertEquals(3000, result.processed());
        assertEquals(3000, service.transactionCount());
        assertEquals(2, result.batch());
    }
}
