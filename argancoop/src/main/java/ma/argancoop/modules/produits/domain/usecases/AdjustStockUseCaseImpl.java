package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.MouvementStock;
import ma.argancoop.modules.produits.domain.repositories.MouvementStockRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of AdjustStockUseCase.
 */
@Service
public class AdjustStockUseCaseImpl implements AdjustStockUseCase {

    private final MouvementStockRepository mouvementStockRepository;

    public AdjustStockUseCaseImpl(MouvementStockRepository mouvementStockRepository) {
        this.mouvementStockRepository = mouvementStockRepository;
    }

    @Override
    public MouvementStock execute(MouvementStock mouvement) {
        return mouvementStockRepository.save(mouvement);
    }
}
