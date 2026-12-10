package ma.argancoop.modules.inventaire.domain.usecases;

import ma.argancoop.modules.inventaire.domain.entities.Inventaire;

import java.util.UUID;

public interface ValiderInventaireUseCase {
    record Input(UUID inventaireId, boolean autoRemlirNonSaisies, String notes) {}
    record Result(Inventaire inventaire, int produitsMisAJour) {}
    Result execute(Input input);
}
