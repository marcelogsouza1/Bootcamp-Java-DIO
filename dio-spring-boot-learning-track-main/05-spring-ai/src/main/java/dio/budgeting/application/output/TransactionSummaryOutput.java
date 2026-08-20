package dio.budgeting.application.output;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public record TransactionSummaryOutput(
        int totalTransactions,
        long totalAmountCents,
        double totalAmountBrl,
        Map<String, CategorySummaryOutput> byCategory
) {
    public record CategorySummaryOutput(int count, long amountCents, double amountBrl) {
        public static CategorySummaryOutput of(int count, long amountCents) {
            double brl = BigDecimal.valueOf(amountCents)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
            return new CategorySummaryOutput(count, amountCents, brl);
        }
    }

    public static TransactionSummaryOutput of(int totalTransactions, long totalAmountCents,
                                               Map<String, CategorySummaryOutput> byCategory) {
        double brl = BigDecimal.valueOf(totalAmountCents)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
        return new TransactionSummaryOutput(totalTransactions, totalAmountCents, brl, byCategory);
    }
}
