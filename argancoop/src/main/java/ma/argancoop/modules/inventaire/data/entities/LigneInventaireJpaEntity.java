package ma.argancoop.modules.inventaire.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "lignes_inventaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneInventaireJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "inventaire_id", nullable = false)
    private UUID inventaireId;

    @Column(name = "produit_id", nullable = false)
    private UUID produitId;

    @Column(name = "stock_theorique", nullable = false)
    private int stockTheorique;

    @Column(name = "stock_physique")
    private Integer stockPhysique;

    @Column
    private Integer ecart;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "nom_produit_snapshot", length = 255)
    private String nomProduitSnapshot;
}
