package ma.argancoop.modules.emballages.data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AchatEmballageDTO(
    UUID id,
    UUID emballageId,
    UUID fournisseurId,
    int quantite,
    BigDecimal prixUnitaire,
    BigDecimal montantTotal,
    LocalDate dateAchat,
    String notes
) {}
