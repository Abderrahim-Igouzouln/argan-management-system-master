package ma.argancoop.modules.fournisseurs.domain.usecases;

import ma.argancoop.modules.fournisseurs.domain.entities.Fournisseur;

/**
 * Use case interface for updating a supplier.
 */
public interface UpdateFournisseurUseCase {
    Fournisseur execute(Fournisseur fournisseur);
}
