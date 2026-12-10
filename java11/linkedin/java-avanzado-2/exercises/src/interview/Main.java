import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@SuppressWarnings({"unused", "DataFlowIssue", "RedundantSuppression"})
public class Main {
    public static void main(String[] args) {
        Transaction[] transactions = new Transaction[]{
                new Transaction("00001723", 5000, "credit", "Initial Load"),
                new Transaction("00001724", 1000, "debit", "HEB purchase"),
                new Transaction("00001725", 1500, "debit", "Texaco fuel"),
                new Transaction("00001726", 100, "fee", "Some fee"),
                new Transaction("00001727", 2000, "credit", "Reload"),
                new Transaction("00001728", 500, "debit", "7-11 purchase"),
                new Transaction("00001729", 1000, "debit", "ATM withdrawal"),
                new Transaction("00001730", 50, "fee", "ATM fee"),};

        Map<String, Integer> summary = summary(transactions);

        assertThat(summary.get("credit"), 7000, "Credit Total");
        assertThat(summary.get("debit"), -4000, "Debit Total");
        assertThat(summary.get("fee"), -150, "Fee Total");
        assertThat(summary.get("reversal"), 0, "Reversal Total");
        assertThat(summary.get("total"), 2850, "Overall Total");
        assertThat(summary.size(), 5, "Summary Size");
    }


    @SuppressWarnings({"unused", "ClassCanBeRecord"})
    private static class Transaction {
        private final String id;
        private final int amount;
        private final String category;
        private final String memo;

        public Transaction(String id, int amount, String category, String memo) {
            this.id = id;
            this.amount = amount;
            this.category = category;
            this.memo = memo;
        }

        public String getId() {
            return id;
        }

        public int getAmount() {
            return amount;
        }

        public String getCategory() {
            return category;
        }

        public String getMemo() {
            return memo;
        }
    }


    private static void assertThat(int actual, int expected, String message) {
        if (expected != actual) {
            throw new IllegalStateException(message + ": expected " + expected + " but was " + actual);
        }
    }


    private static Map<String, Integer> summary(Transaction... transactions) {
        /*Map<String, Integer> summary = new HashMap<>(Map.of("credit",0,"debit",0,"fee", 0, "reversal", 0, "total", 0));

        for( Transaction transaction : transactions){
            int sign = switch (transaction.category){
                case "debit", "fee" -> -1;
                default -> 1;
            };
             summary.merge(transaction.getCategory(), transaction.getAmount() * sign,
                     Integer::sum);
        }
        summary.put("total", summary.values().stream()
                .mapToInt(Integer::intValue)
                .sum());
        */
        Map<String, Integer> summary = Arrays.stream(transactions)
                .collect(Collectors.groupingBy(Transaction::getCategory,
                        Collectors.summingInt(t ->
                                switch(t.getCategory()) {
                                    case "debit", "fee" -> -1 * t.getAmount();
                                    default -> t.getAmount();
                                })));

        summary.putIfAbsent("reversal", 0);
        summary.put("total", summary.values().stream()
                .mapToInt(Integer::intValue)
                .sum());


        return summary;
    }
}