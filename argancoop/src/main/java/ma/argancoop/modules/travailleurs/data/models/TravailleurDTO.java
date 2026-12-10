package ma.argancoop.modules.travailleurs.data.models;

import java.math.BigDecimal;
import java.util.UUID;

public record TravailleurDTO(
    UUID id,
    String nom,
    String prenom,
    String cin,
    String telephone,
    BigDecimal tauxJournalier,
    String tachePrincipale,
    boolean actif
) {}
