package dio.budgeting.application;

import dio.budgeting.application.output.TransactionSummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SummarizeTransactionsUseCase")
class SummarizeTransactionsUseCaseTest {

    @Mock
    private TransactionRepository repository;

    private SummarizeTransactionsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new SummarizeTransactionsUseCase(repository);
    }

    @Test
    @DisplayName("deve retornar resumo vazio quando não há transações")
    void shouldReturnEmptySummaryWhenNoTransactions() {
        when(repository.findAll()).thenReturn(List.of());

        TransactionSummaryOutput result = useCase.execute();

        assertThat(result.totalTransactions()).isZero();
        assertThat(result.totalAmountCents()).isZero();
        assertThat(result.totalAmountBrl()).isZero();
        assertThat(result.byCategory()).isEmpty();
    }

    @Test
    @DisplayName("deve calcular o total e agrupamento por categoria corretamente")
    void shouldCalculateTotalAndGroupByCategory() {
        var tx1 = new Transaction(new TransactionId(), "Mercado", 10000L, Category.GROCERIES);
        var tx2 = new Transaction(new TransactionId(), "Padaria", 2000L, Category.GROCERIES);
        var tx3 = new Transaction(new TransactionId(), "Remédio", 5000L, Category.PHARMA);
        when(repository.findAll()).thenReturn(List.of(tx1, tx2, tx3));

        TransactionSummaryOutput result = useCase.execute();

        assertThat(result.totalTransactions()).isEqualTo(3);
        assertThat(result.totalAmountCents()).isEqualTo(17000L);
        assertThat(result.byCategory()).containsKey("GROCERIES");
        assertThat(result.byCategory()).containsKey("PHARMA");

        var groceries = result.byCategory().get("GROCERIES");
        assertThat(groceries.count()).isEqualTo(2);
        assertThat(groceries.amountCents()).isEqualTo(12000L);

        var pharma = result.byCategory().get("PHARMA");
        assertThat(pharma.count()).isEqualTo(1);
        assertThat(pharma.amountCents()).isEqualTo(5000L);
    }

    @Test
    @DisplayName("deve converter centavos para reais corretamente")
    void shouldConvertCentsToReaisCorrectly() {
        var tx = new Transaction(new TransactionId(), "Uber", 1550L, Category.TRANSPORT);
        when(repository.findAll()).thenReturn(List.of(tx));

        TransactionSummaryOutput result = useCase.execute();

        assertThat(result.totalAmountBrl()).isEqualTo(1550.0);
        var transport = result.byCategory().get("TRANSPORT");
        assertThat(transport.amountBrl()).isEqualTo(1550.0);
    }
}
