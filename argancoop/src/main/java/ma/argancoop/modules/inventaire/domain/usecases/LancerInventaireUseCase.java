package ma.argancoop.modules.inventaire.domain.usecases;

import ma.argancoop.modules.inventaire.domain.entities.Inventaire;

import java.util.UUID;

public interface LancerInventaireUseCase {
    record Input(String notes, UUID creePar) {}
    Inventaire execute(Input input);
}
