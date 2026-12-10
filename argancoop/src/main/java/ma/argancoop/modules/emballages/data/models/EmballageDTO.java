package ma.argancoop.modules.emballages.data.models;

import ma.argancoop.modules.emballages.domain.entities.TypeEmballage;

import java.util.UUID;

public record EmballageDTO(
    UUID id,
    String nomFr,
    String nomAr,
    TypeEmballage typeEmballage,
    String unite,
    int stockActuel,
    int stockMinimum,
    String dimensions
) {}
