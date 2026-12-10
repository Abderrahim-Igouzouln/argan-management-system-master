package ma.argancoop.modules.commandes.domain.usecases;

import ma.argancoop.modules.commandes.domain.entities.Commande;

import java.util.UUID;

public interface DuplicateCommandeUseCase {
    record Input(UUID commandeId, UUID creePar) {}
    Commande execute(Input input);
}
