package ma.argancoop.modules.fournisseurs.domain.usecases;

import ma.argancoop.modules.fournisseurs.domain.entities.Fournisseur;

/**
 * Use case interface for creating a supplier.
 */
public interface CreateFournisseurUseCase {
    Fournisseur execute(Fournisseur fournisseur);
}
