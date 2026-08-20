package dio.budgeting.infrastructure.http.response;

import dio.budgeting.application.output.TransactionSummaryOutput;
import dio.budgeting.application.output.TransactionSummaryOutput.CategorySummaryOutput;

import java.util.Map;
import java.util.stream.Collectors;

public record TransactionSummaryResponse(
        int totalTransactions,
        long totalAmountCents,
        double totalAmountBrl,
        Map<String, CategorySummaryResponse> byCategory
) {
    public record CategorySummaryResponse(int count, long amountCents, double amountBrl) {
        public static CategorySummaryResponse from(CategorySummaryOutput output) {
            return new CategorySummaryResponse(output.count(), output.amountCents(), output.amountBrl());
        }
    }

    public static TransactionSummaryResponse from(TransactionSummaryOutput output) {
        var byCategory = output.byCategory().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> CategorySummaryResponse.from(e.getValue())));

        return new TransactionSummaryResponse(
                output.totalTransactions(),
                output.totalAmountCents(),
                output.totalAmountBrl(),
                byCategory);
    }
}
