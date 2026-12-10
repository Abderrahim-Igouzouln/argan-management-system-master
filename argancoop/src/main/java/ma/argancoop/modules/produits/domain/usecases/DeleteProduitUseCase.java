package ma.argancoop.modules.produits.domain.usecases;

/**
 * Use case interface for deleting a product.
 */
public interface DeleteProduitUseCase {
    void execute(Long id);
}
