package dio.budgeting.application;

import dio.budgeting.application.output.TransactionSummaryOutput;
import dio.budgeting.application.output.TransactionSummaryOutput.CategorySummaryOutput;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SummarizeTransactionsUseCase {

    private final TransactionRepository transactionRepository;

    public SummarizeTransactionsUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "summarize-transactions",
            description = "Retorna um resumo financeiro com o total gasto e o gasto agrupado por categoria")
    public TransactionSummaryOutput execute() {
        var transactions = transactionRepository.findAll();

        if (transactions.isEmpty()) {
            return TransactionSummaryOutput.of(0, 0L, Map.of());
        }

        Map<String, int[]> categoryAccumulator = new HashMap<>();
        AtomicLong grandTotal = new AtomicLong(0);

        for (var tx : transactions) {
            String cat = tx.getCategory().name();
            categoryAccumulator.computeIfAbsent(cat, k -> new int[]{0, 0});
            categoryAccumulator.get(cat)[0]++;
            categoryAccumulator.get(cat)[1] += (int) tx.getAmount();
            grandTotal.addAndGet(tx.getAmount());
        }

        Map<String, CategorySummaryOutput> byCategory = new HashMap<>();
        categoryAccumulator.forEach((cat, data) ->
                byCategory.put(cat, CategorySummaryOutput.of(data[0], data[1])));

        return TransactionSummaryOutput.of(transactions.size(), grandTotal.get(), byCategory);
    }
}
