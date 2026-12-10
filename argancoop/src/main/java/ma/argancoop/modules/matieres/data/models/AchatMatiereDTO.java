package ma.argancoop.modules.matieres.data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AchatMatiereDTO(
    UUID id,
    UUID matiereId,
    UUID fournisseurId,
    BigDecimal quantite,
    BigDecimal prixUnitaire,
    BigDecimal montantTotal,
    LocalDate dateAchat,
    String numeroLot,
    String notes
) {}
