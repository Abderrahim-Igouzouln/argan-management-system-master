package ma.argancoop.modules.emballages.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class AchatEmballage {
    private final UUID id;
    private UUID emballageId;
    private UUID fournisseurId;
    private int quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal montantTotal;
    private LocalDate dateAchat;
    private String notes;
    private LocalDateTime createdAt;

    public BigDecimal getMontantTotal() {
        if (montantTotal != null) return montantTotal;
        if (prixUnitaire != null) {
            return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
        }
        return BigDecimal.ZERO;
    }
}
