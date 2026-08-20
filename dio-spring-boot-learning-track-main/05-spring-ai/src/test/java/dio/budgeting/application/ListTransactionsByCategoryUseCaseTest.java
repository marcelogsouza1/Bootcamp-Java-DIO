package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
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
@DisplayName("ListTransactionsByCategoryUseCase")
class ListTransactionsByCategoryUseCaseTest {

    @Mock
    private TransactionRepository repository;

    private ListTransactionsByCategoryUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListTransactionsByCategoryUseCase(repository);
    }

    @Test
    @DisplayName("deve retornar lista de transações para a categoria informada")
    void shouldReturnTransactionsForGivenCategory() {
        var tx1 = new Transaction(new TransactionId(), "Pão e leite", 2500L, Category.GROCERIES);
        var tx2 = new Transaction(new TransactionId(), "Arroz e feijão", 4000L, Category.GROCERIES);
        when(repository.findAllByCategory(Category.GROCERIES)).thenReturn(List.of(tx1, tx2));

        List<TransactionOutput> result = useCase.execute(Category.GROCERIES);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(TransactionOutput::category).containsOnly("GROCERIES");
        verify(repository, times(1)).findAllByCategory(Category.GROCERIES);
    }

    @Test
    @DisplayName("deve retornar lista vazia quando não há transações na categoria")
    void shouldReturnEmptyListWhenNoCategoryMatch() {
        when(repository.findAllByCategory(Category.ENTERTAINMENT)).thenReturn(List.of());

        List<TransactionOutput> result = useCase.execute(Category.ENTERTAINMENT);

        assertThat(result).isEmpty();
    }
}
