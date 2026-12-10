package ma.argancoop.modules.commandes.data.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "lignes_commande")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneCommandeJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "commande_id")
    private UUID commandeId;

    @Column(name = "produit_id", nullable = false)
    private UUID produitId;

    @Column(name = "nom_produit_snapshot", nullable = false, length = 200)
    private String nomProduitSnapshot;

    @Column(nullable = false)
    private int quantite;

    @Column(name = "prix_unitaire", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    /** Discount as decimal fraction (e.g. 0.10 = 10%) */
    @Column(name = "remise_ligne", precision = 5, scale = 4)
    @Builder.Default
    private BigDecimal remiseLigne = BigDecimal.ZERO;

    @Column(name = "sous_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal sousTotal;
}
