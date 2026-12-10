package ma.argancoop.modules.produits;

import ma.argancoop.modules.produits.domain.entities.MouvementStock;
import ma.argancoop.modules.produits.domain.repositories.MouvementStockRepository;
import ma.argancoop.modules.produits.domain.usecases.AdjustStockUseCaseImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdjustStockUseCaseTest {

    @Mock
    private MouvementStockRepository mouvementStockRepository;

    @InjectMocks
    private AdjustStockUseCaseImpl useCase;

    @Test
    void execute_shouldSaveAndReturnMouvement() {
        var mouvement = new MouvementStock();
        when(mouvementStockRepository.save(mouvement)).thenReturn(mouvement);

        var result = useCase.execute(mouvement);

        assertSame(mouvement, result);
        verify(mouvementStockRepository).save(mouvement);
    }

    @Test
    void execute_shouldDelegateToRepository() {
        var mouvement = new MouvementStock();
        var saved = new MouvementStock();
        when(mouvementStockRepository.save(mouvement)).thenReturn(saved);

        var result = useCase.execute(mouvement);

        assertEquals(saved, result);
        verify(mouvementStockRepository, times(1)).save(mouvement);
        verifyNoMoreInteractions(mouvementStockRepository);
    }

    @Test
    void execute_whenRepositoryReturnsNull_shouldReturnNull() {
        var mouvement = new MouvementStock();
        when(mouvementStockRepository.save(mouvement)).thenReturn(null);

        var result = useCase.execute(mouvement);

        assertNull(result);
    }
}
