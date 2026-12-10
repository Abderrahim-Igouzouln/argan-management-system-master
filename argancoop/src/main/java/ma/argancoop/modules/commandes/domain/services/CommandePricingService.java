package ma.argancoop.modules.commandes.domain.services;

import ma.argancoop.modules.commandes.domain.entities.Commande;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CommandePricingService {

    private static final BigDecimal DEFAULT_TAUX_TVA = BigDecimal.valueOf(0.20);

    public BigDecimal calculerSousTotal(Commande commande) {
        return commande.getSousTotal();
    }

    public BigDecimal calculerRemise(Commande commande) {
        return commande.getMontantRemise();
    }

    public BigDecimal calculerTVA(Commande commande) {
        return commande.getTotalHT().multiply(DEFAULT_TAUX_TVA).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculerTotalTTC(Commande commande) {
        BigDecimal frais = commande.getFraisLivraison() != null ? commande.getFraisLivraison() : BigDecimal.ZERO;
        return commande.getTotalHT()
                .add(calculerTVA(commande))
                .add(frais)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
