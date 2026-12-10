package ma.argancoop.modules.matieres.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class MatierePremiere {
    private final UUID id;
    private String nomFr;
    private String nomAr;
    private TypeMatiere typeMatiere;
    private String unite;
    private BigDecimal prixUnitaireMoyen;
    private BigDecimal stockActuel;
    private BigDecimal stockMinimum;
    private UUID fournisseurPrincipalId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public boolean isStockInsuffisant() {
        return stockActuel != null && stockMinimum != null && stockActuel.compareTo(stockMinimum) < 0;
    }

    public void ajusterStock(BigDecimal quantite) {
        if (stockActuel == null) stockActuel = BigDecimal.ZERO;
        this.stockActuel = this.stockActuel.add(quantite);
    }
}
