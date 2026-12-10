package ma.argancoop.modules.commandes.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class Commande {
    private final UUID id;
    private String numero;
    private UUID clientId;
    private List<LigneCommande> lignes;
    private StatutCommande statut;
    private LocalDateTime dateCommande;
    private LocalDateTime dateLivraison;
    private BigDecimal remise;
    private BigDecimal fraisLivraison;
    private String notes;
    private UUID creePar;
    private String motifAnnulation;

    public BigDecimal getSousTotal() {
        return lignes.stream()
                .map(LigneCommande::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantRemise() {
        if (remise == null || remise.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return getSousTotal().multiply(remise).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalHT() {
        return getSousTotal().subtract(getMontantRemise());
    }

    public BigDecimal getTVA() {
        return getTotalHT().multiply(BigDecimal.valueOf(0.20)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getGrandTotal() {
        BigDecimal frais = fraisLivraison != null ? fraisLivraison : BigDecimal.ZERO;
        return getTotalHT().add(getTVA()).add(frais).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isAnnulable() {
        return statut == StatutCommande.EN_ATTENTE || statut == StatutCommande.CONFIRMEE;
    }

    public void annuler(String motif) {
        if (!isAnnulable()) {
            throw new IllegalStateException("Impossible d'annuler une commande au statut " + statut);
        }
        this.statut = StatutCommande.ANNULEE;
        this.motifAnnulation = motif;
    }

    public void confirmer() {
        if (statut != StatutCommande.EN_ATTENTE) {
            throw new IllegalStateException("Seules les commandes en attente peuvent être confirmées");
        }
        this.statut = StatutCommande.CONFIRMEE;
    }

    public void marquerLivree() {
        if (statut != StatutCommande.CONFIRMEE && statut != StatutCommande.EN_PREPARATION) {
            throw new IllegalStateException("Impossible de marquer livrée depuis " + statut);
        }
        this.statut = StatutCommande.LIVREE;
        this.dateLivraison = LocalDateTime.now();
    }
}
