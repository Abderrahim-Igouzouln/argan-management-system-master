package ma.argancoop.modules.inventaire.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class Inventaire {
    private final UUID id;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private StatutInventaire statut;
    private String notes;
    private UUID creePar;
    private LocalDateTime createdAt;
    private List<LigneInventaire> lignes;

    public boolean isTerminable() {
        return statut == StatutInventaire.EN_COURS;
    }

    public boolean isValidable() {
        return statut == StatutInventaire.TERMINE;
    }

    public void terminer() {
        if (statut != StatutInventaire.EN_COURS) {
            throw new IllegalStateException("Seul un inventaire en cours peut être terminé");
        }
        this.statut = StatutInventaire.TERMINE;
        this.dateFin = LocalDateTime.now();
    }

    public void valider() {
        if (statut != StatutInventaire.TERMINE) {
            throw new IllegalStateException("Seul un inventaire terminé peut être validé");
        }
        this.statut = StatutInventaire.VALIDE;
    }

    public boolean isClos() {
        return statut == StatutInventaire.TERMINE || statut == StatutInventaire.VALIDE;
    }

    public long countNonSaisies() {
        return lignes.stream().filter(l -> !l.isSaisie()).count();
    }

    public long countEcarts() {
        return lignes.stream().filter(LigneInventaire::hasEcartSignificatif).count();
    }
}
