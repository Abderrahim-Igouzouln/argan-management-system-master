package ma.argancoop.modules.commandes.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Getter
@Builder
public class LigneCommande {
    private final UUID id;
    private UUID commandeId;
    private UUID produitId;
    private String nomProduitSnapshot;
    private int quantite;
    private BigDecimal prixUnitaire;

    public BigDecimal getSousTotal() {
        return BigDecimal.valueOf(quantite)
                .multiply(prixUnitaire)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void updateQuantite(int nouvelleQuantite) {
        if (nouvelleQuantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        this.quantite = nouvelleQuantite;
    }
}
