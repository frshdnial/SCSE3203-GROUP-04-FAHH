package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.springframework.stereotype.Service;

/**
 * M7 demonstration engine. Creates deterministic synthetic feeds so every demo run is repeatable.
 * In production, replace the generators with imported eWallet and bank-statement repositories.
 */
@Service
public class ReconciliationService {
    private static final LocalDate AS_AT = LocalDate.of(2026, 12, 4);
    private static final int SEED_SIZE = 3000;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private final List<ReconRow> transactions = new ArrayList<>();
    private final List<UnclaimedFund> funds = new ArrayList<>();
    private long batchNumber = 1;

    public ReconciliationService() { seedTransactions(); seedUnclaimedFunds(); }

    private void seedTransactions() {
        Random random = new Random(7042026L);
        LocalDate start = AS_AT.minusDays(6);
        for (int i = 1; i <= SEED_SIZE; i++) {
            String ref = String.format("EW%08d", i);
            BigDecimal amount = BigDecimal.valueOf(25 + random.nextInt(497500) / 100.0).setScale(2, RoundingMode.HALF_UP);
            LocalDate date = start.plusDays((i - 1) % 7);
            String customer = customerName(i);
            String bank = bankName(i);
            // Fixed distribution: ~94% matched, remaining records are controlled exceptions.
            int bucket = i % 100;
            String status;
            BigDecimal bankAmount = amount;
            String bankRef = ref;
            String note = "Amount and reference matched";
            if (bucket == 0 || bucket == 1) {
                status = "MISSING_BANK"; bankRef = "—"; bankAmount = null;
                note = "eWallet credit has no corresponding bank entry";
            } else if (bucket == 2 || bucket == 3) {
                status = "BANK_ONLY"; bankRef = "BK" + ref.substring(2);
                bankAmount = amount; note = "Bank statement entry has no eWallet record";
            } else if (bucket == 4 || bucket == 5) {
                status = "AMOUNT_MISMATCH"; bankAmount = amount.add(BigDecimal.valueOf(10 + (i % 90))).setScale(2);
                note = "Reference found but transaction amount differs";
            } else {
                status = "MATCHED";
            }
            transactions.add(new ReconRow("BANK_ONLY".equals(status) ? "—" : ref, bankRef, customer, bank, date,
                    "BANK_ONLY".equals(status) ? null : amount, bankAmount, status, note));
        }
    }

    private void seedUnclaimedFunds() {
        Random random = new Random(1707L);
        String[] reasons = {"Maturity benefit", "Unclaimed takaful surplus", "Policy refund", "Death benefit",
                "Medical claim reimbursement", "Premium adjustment"};
        for (int i = 1; i <= 180; i++) {
            int days = switch (i % 5) {
                case 0 -> 365 + random.nextInt(360);
                case 1 -> 180 + random.nextInt(185);
                case 2 -> 90 + random.nextInt(90);
                case 3 -> 30 + random.nextInt(60);
                default -> 5 + random.nextInt(25);
            };
            BigDecimal amount = BigDecimal.valueOf(100 + random.nextInt(250000) / 100.0).setScale(2, RoundingMode.HALF_UP);
            String status = i % 13 == 0 ? "CLAIM_INITIATED" : (i % 17 == 0 ? "UNDER_REVIEW" : "UNCLAIMED");
            funds.add(new UnclaimedFund(String.format("UF-%05d", i), customerName(i + 91), reasons[i % reasons.length],
                    AS_AT.minusDays(days), days, amount, status, "W" + String.format("%03d", (i % 40) + 1)));
        }
    }

    private String customerName(int n) {
        String[] first = {"Aisyah", "Daniel", "Nurul", "Ahmad", "Siti", "Wong", "Raj", "Kavitha", "Lim", "Farah"};
        String[] last = {"Rahman", "Lim", "Hassan", "Ismail", "Kamal", "Tan", "Muniandy", "Subramaniam", "Ong", "Yusof"};
        return first[n % first.length] + " " + last[(n * 7) % last.length];
    }
    private String bankName(int n) {
        String[] banks = {"Maybank", "CIMB", "Public Bank", "RHB", "Hong Leong", "Bank Islam"};
        return banks[n % banks.length];
    }

    public synchronized RunResult runReconciliation() {
        // Re-run is idempotent for this deterministic imported batch: refresh the result set, don't duplicate it.
        transactions.clear();
        seedTransactions();
        batchNumber++;
        long matched = transactions.stream().filter(r -> "MATCHED".equals(r.status)).count();
        return new RunResult(transactions.size(), matched, transactions.size() - matched, batchNumber);
    }

    public synchronized Summary summary() {
        long matched = transactions.stream().filter(r -> "MATCHED".equals(r.status)).count();
        long exceptions = transactions.size() - matched;
        BigDecimal ewallet = transactions.stream().filter(r -> r.ewalletAmount != null).map(r -> r.ewalletAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal bank = transactions.stream().filter(r -> r.bankAmount != null).map(r -> r.bankAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal difference = ewallet.subtract(bank).abs();
        double rate = transactions.isEmpty() ? 0 : matched * 100.0 / transactions.size();
        return new Summary(transactions.size(), matched, exceptions, rate,
                money(ewallet), money(bank), money(difference), batchNumber);
    }

    public synchronized Map<String, AgingBucket> aging() {
        LinkedHashMap<String, AgingBucket> map = new LinkedHashMap<>();
        map.put("0–30 days", new AgingBucket("0–30 days", 0, BigDecimal.ZERO, "fresh"));
        map.put("31–90 days", new AgingBucket("31–90 days", 0, BigDecimal.ZERO, "watch"));
        map.put("91–180 days", new AgingBucket("91–180 days", 0, BigDecimal.ZERO, "attention"));
        map.put("181–365 days", new AgingBucket("181–365 days", 0, BigDecimal.ZERO, "high"));
        map.put("Over 365 days", new AgingBucket("Over 365 days", 0, BigDecimal.ZERO, "critical"));
        for (UnclaimedFund f : funds) {
            String key = f.daysOutstanding <= 30 ? "0–30 days" : f.daysOutstanding <= 90 ? "31–90 days"
                    : f.daysOutstanding <= 180 ? "91–180 days" : f.daysOutstanding <= 365 ? "181–365 days" : "Over 365 days";
            AgingBucket old = map.get(key);
            map.put(key, new AgingBucket(key, old.count + 1, old.amount.add(f.amount), old.css));
        }
        return map;
    }

    public synchronized List<ReconRow> exceptions(int limit) {
        return transactions.stream().filter(r -> !"MATCHED".equals(r.status)).limit(limit).toList();
    }
    public synchronized List<ReconRow> searchTransactions(String status, String query, int limit) {
        String s = safeStatus(status), q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return transactions.stream().filter(r -> s.equals("ALL") || r.status.equals(s))
                .filter(r -> q.isEmpty() || r.ewalletRef.toLowerCase().contains(q) || r.customer.toLowerCase().contains(q)
                        || r.bank.toLowerCase().contains(q) || r.status.toLowerCase().contains(q))
                .limit(limit).toList();
    }
    public synchronized long searchCount(String status, String query) { return searchTransactions(status, query, Integer.MAX_VALUE).size(); }
    public synchronized Map<String, Long> statusCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("ALL", (long) transactions.size());
        for (String s : List.of("MATCHED", "MISSING_BANK", "BANK_ONLY", "AMOUNT_MISMATCH"))
            counts.put(s, transactions.stream().filter(r -> r.status.equals(s)).count());
        return counts;
    }
    public synchronized List<UnclaimedFund> unclaimed(String age) {
        String a = safeAge(age);
        return funds.stream().filter(f -> a.equals("ALL") || switch (a) {
            case "0-30" -> f.daysOutstanding <= 30;
            case "31-90" -> f.daysOutstanding >= 31 && f.daysOutstanding <= 90;
            case "91-180" -> f.daysOutstanding >= 91 && f.daysOutstanding <= 180;
            case "181-365" -> f.daysOutstanding >= 181 && f.daysOutstanding <= 365;
            case "365+" -> f.daysOutstanding > 365;
            default -> true;
        }).sorted(Comparator.comparingInt(UnclaimedFund::getDaysOutstanding).reversed()).toList();
    }
    public synchronized String unclaimedTotalText() {
        return money(funds.stream().filter(f -> "UNCLAIMED".equals(f.status)).map(UnclaimedFund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }
    public int transactionCount() { return transactions.size(); }
    public String safeStatus(String status) {
        String s = status == null ? "ALL" : status.toUpperCase(Locale.ROOT);
        return Set.of("ALL","MATCHED","MISSING_BANK","BANK_ONLY","AMOUNT_MISMATCH").contains(s) ? s : "ALL";
    }
    public String safeAge(String age) {
        String a = age == null ? "ALL" : age;
        return Set.of("ALL","0-30","31-90","91-180","181-365","365+").contains(a) ? a : "ALL";
    }
    public synchronized String exportCsv() {
        StringBuilder out = new StringBuilder("eWallet Reference,Bank Reference,Customer,Bank,Date,eWallet Amount (RM),Bank Amount (RM),Status,Exception\n");
        for (ReconRow r : transactions) {
            out.append(csv(r.ewalletRef)).append(',').append(csv(r.bankRef)).append(',').append(csv(r.customer)).append(',')
               .append(csv(r.bank)).append(',').append(r.date).append(',').append(r.ewalletAmount == null ? "" : r.ewalletAmount).append(',')
               .append(r.bankAmount == null ? "" : r.bankAmount).append(',').append(r.status).append(',').append(csv(r.note)).append('\n');
        }
        return out.toString();
    }
    private String csv(String value) { return "\"" + value.replace("\"", "\"\"") + "\""; }
    private String money(BigDecimal n) { return "RM " + n.setScale(2, RoundingMode.HALF_UP).toPlainString(); }

    public record RunResult(int processed, long matched, long exceptions, long batch) {}
    public record Summary(int total, long matched, long exceptions, double matchRate, String ewalletTotal,
                          String bankTotal, String difference, long batch) {}
    public static class AgingBucket {
        private final String label, css; private final int count; private final BigDecimal amount;
        AgingBucket(String label, int count, BigDecimal amount, String css) { this.label=label; this.count=count; this.amount=amount; this.css=css; }
        public String getLabel(){return label;} public int getCount(){return count;} public String getAmountText(){return "RM "+amount.setScale(2,RoundingMode.HALF_UP).toPlainString();}
        public String getCss(){return css;}
    }
    public static class ReconRow {
        private final String ewalletRef, bankRef, customer, bank, status, note;
        private final LocalDate date; private final BigDecimal ewalletAmount, bankAmount;
        ReconRow(String er,String br,String c,String b,LocalDate d,BigDecimal ea,BigDecimal ba,String s,String n) {
            ewalletRef=er;bankRef=br;customer=c;bank=b;date=d;ewalletAmount=ea;bankAmount=ba;status=s;note=n;
        }
        public String getEwalletRef(){return ewalletRef;} public String getBankRef(){return bankRef;} public String getCustomer(){return customer;}
        public String getBank(){return bank;} public String getDateText(){return date.format(DATE);}
        public String getEwalletAmountText(){return ewalletAmount==null?"—":"RM "+ewalletAmount.toPlainString();}
        public String getBankAmountText(){return bankAmount==null?"—":"RM "+bankAmount.toPlainString();}
        public String getStatus(){return status;} public String getStatusLabel(){return switch(status){case "MATCHED"->"Matched";case "MISSING_BANK"->"Missing bank entry";case "BANK_ONLY"->"Bank only";default->"Amount mismatch";};}
        public String getCss(){return status.equals("MATCHED")?"approved":"rejected";} public String getNote(){return note;}
    }
    public static class UnclaimedFund {
        private final String id, customer, reason, status, wallet; private final LocalDate since; private final int daysOutstanding; private final BigDecimal amount;
        UnclaimedFund(String id,String customer,String reason,LocalDate since,int days,BigDecimal amount,String status,String wallet) {
            this.id=id;this.customer=customer;this.reason=reason;this.since=since;this.daysOutstanding=days;this.amount=amount;this.status=status;this.wallet=wallet;
        }
        public String getId(){return id;} public String getCustomer(){return customer;} public String getReason(){return reason;}
        public String getSinceText(){return since.format(DATE);} public int getDaysOutstanding(){return daysOutstanding;}
        public String getAmountText(){return "RM "+amount.toPlainString();} public BigDecimal getAmount(){return amount;} public String getStatus(){return status;}
        public String getStatusLabel(){return status.equals("UNCLAIMED")?"Unclaimed":status.equals("CLAIM_INITIATED")?"Claim initiated":"Under review";}
        public String getWallet(){return wallet;}
    }
}
