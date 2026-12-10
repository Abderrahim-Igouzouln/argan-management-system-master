package ma.argancoop.modules.emballages.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.argancoop.modules.emballages.domain.entities.TypeEmballage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "emballages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmballageJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nom_fr", length = 200, nullable = false)
    private String nomFr;

    @Column(name = "nom_ar", length = 200, nullable = false)
    private String nomAr;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_emballage", length = 30, nullable = false)
    private TypeEmballage typeEmballage;

    @Column(length = 20, nullable = false)
    private String unite;

    @Column(name = "prix_unitaire_moyen", precision = 10, scale = 2)
    private BigDecimal prixUnitaireMoyen;

    @Column(name = "stock_actuel", nullable = false)
    private int stockActuel;

    @Column(name = "stock_minimum", nullable = false)
    private int stockMinimum;

    @Column(name = "fournisseur_principal_id")
    private UUID fournisseurPrincipalId;

    @Column(length = 100)
    private String dimensions;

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
