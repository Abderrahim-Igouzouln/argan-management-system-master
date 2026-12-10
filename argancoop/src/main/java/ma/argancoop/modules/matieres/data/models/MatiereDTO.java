package ma.argancoop.modules.matieres.data.models;

import ma.argancoop.modules.matieres.domain.entities.TypeMatiere;

import java.math.BigDecimal;
import java.util.UUID;

public record MatiereDTO(
    UUID id,
    String nomFr,
    String nomAr,
    TypeMatiere typeMatiere,
    String unite,
    BigDecimal stockActuel,
    BigDecimal stockMinimum
) {}
