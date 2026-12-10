package ma.argancoop.modules.matieres.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.argancoop.modules.matieres.domain.entities.TypeMatiere;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "matieres_premieres")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatiereJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nom_fr", length = 200, nullable = false)
    private String nomFr;

    @Column(name = "nom_ar", length = 200, nullable = false)
    private String nomAr;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_matiere", length = 30, nullable = false)
    private TypeMatiere typeMatiere;

    @Column(length = 20, nullable = false)
    private String unite;

    @Column(name = "prix_unitaire_moyen", precision = 10, scale = 2)
    private BigDecimal prixUnitaireMoyen;

    @Column(name = "stock_actuel", precision = 10, scale = 2, nullable = false)
    private BigDecimal stockActuel;

    @Column(name = "stock_minimum", precision = 10, scale = 2, nullable = false)
    private BigDecimal stockMinimum;

    @Column(name = "fournisseur_principal_id")
    private UUID fournisseurPrincipalId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
