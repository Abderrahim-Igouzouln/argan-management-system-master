package ma.argancoop.modules.matieres.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class AchatMatiere {
    private final UUID id;
    private UUID matiereId;
    private UUID fournisseurId;
    private BigDecimal quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal montantTotal;
    private LocalDate dateAchat;
    private String numeroLot;
    private String notes;
    private LocalDateTime createdAt;

    public BigDecimal getMontantTotal() {
        if (montantTotal != null) return montantTotal;
        if (quantite != null && prixUnitaire != null) {
            return quantite.multiply(prixUnitaire);
        }
        return BigDecimal.ZERO;
    }
}
