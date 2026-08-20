package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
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

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PersistTransactionUseCase")
class PersistTransactionUseCaseTest {

    @Mock
    private TransactionRepository repository;

    private PersistTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PersistTransactionUseCase(repository);
    }

    @Test
    @DisplayName("deve persistir transação válida e retornar output correto")
    void shouldPersistValidTransaction() {
        var input = new PersistTransactionInput("Compra no mercado", 5000L, Category.GROCERIES);
        var saved = new Transaction(new TransactionId(), "Compra no mercado", 5000L, Category.GROCERIES);
        when(repository.save(any())).thenReturn(saved);

        TransactionOutput output = useCase.execute(input);

        assertThat(output).isNotNull();
        assertThat(output.description()).isEqualTo("Compra no mercado");
        assertThat(output.value()).isEqualTo(5000.00);
        assertThat(output.category()).isEqualTo("GROCERIES");
        verify(repository, times(1)).save(any());
    }

    @Test
    @DisplayName("deve lançar exceção quando amount for zero")
    void shouldThrowWhenAmountIsZero() {
        var input = new PersistTransactionInput("Descrição", 0L, Category.AUTO);

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maior que zero");

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("deve lançar exceção quando amount for negativo")
    void shouldThrowWhenAmountIsNegative() {
        var input = new PersistTransactionInput("Descrição", -100L, Category.PHARMA);

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maior que zero");

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("deve lançar exceção quando description for vazia")
    void shouldThrowWhenDescriptionIsBlank() {
        var input = new PersistTransactionInput("   ", 1000L, Category.RESTAURANT);

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("descrição");

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("deve lançar exceção quando description for nula")
    void shouldThrowWhenDescriptionIsNull() {
        var input = new PersistTransactionInput(null, 1000L, Category.HEALTH);

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("descrição");

        verifyNoInteractions(repository);
    }
}
