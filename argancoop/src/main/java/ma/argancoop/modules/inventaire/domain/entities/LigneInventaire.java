package ma.argancoop.modules.inventaire.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class LigneInventaire {
    private final UUID id;
    private UUID inventaireId;
    private UUID produitId;
    private int stockTheorique;
    private Integer stockPhysique;
    private Integer ecart;
    private String notes;
    private String nomProduitSnapshot;

    public void saisirStockPhysique(int stockPhysique) {
        this.stockPhysique = stockPhysique;
        this.ecart = stockPhysique - this.stockTheorique;
    }

    public void autoRemplir() {
        this.stockPhysique = this.stockTheorique;
        this.ecart = 0;
    }

    public boolean isSaisie() {
        return stockPhysique != null;
    }

    public boolean hasEcartSignificatif() {
        return ecart != null && ecart != 0;
    }
}
