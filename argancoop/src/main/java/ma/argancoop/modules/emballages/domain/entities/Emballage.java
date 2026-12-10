package ma.argancoop.modules.emballages.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class Emballage {
    private final UUID id;
    private String nomFr;
    private String nomAr;
    private TypeEmballage typeEmballage;
    private String unite;
    private BigDecimal prixUnitaireMoyen;
    private int stockActuel;
    private int stockMinimum;
    private UUID fournisseurPrincipalId;
    private String dimensions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public boolean isStockInsuffisant() {
        return stockActuel < stockMinimum;
    }

    public void ajouterStock(int quantite) {
        this.stockActuel += quantite;
    }
}
