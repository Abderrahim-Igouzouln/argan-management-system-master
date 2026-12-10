package ma.argancoop.modules.commandes.domain.usecases;

import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.LigneCommande;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CreateCommandeUseCase {
    record Input(UUID clientId, List<LigneInput> lignes, BigDecimal remise, BigDecimal fraisLivraison,
                 String notes, UUID creePar) {}
    record LigneInput(UUID produitId, String nomProduit, int quantite, BigDecimal prixUnitaire) {}
    Commande execute(Input input);
}
