package ma.argancoop.modules.produits.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "produits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reference", length = 20, unique = true, nullable = false)
    private String reference;

    @Column(name = "nom_fr", length = 200, nullable = false)
    private String nomFr;

    @Column(name = "nom_ar", length = 200, nullable = false)
    private String nomAr;

    @Column(length = 30, nullable = false)
    private String categorie;

    @Column(length = 20, nullable = false)
    private String unite;

    @Column(name = "prix_vente", precision = 10, scale = 2, nullable = false)
    private BigDecimal prixVente;

    @Column(name = "prix_revient", precision = 10, scale = 2)
    private BigDecimal prixRevient;

    @Column(name = "stock_actuel", nullable = false)
    private int stockActuel;

    @Column(name = "stock_minimum", nullable = false)
    private int stockMinimum;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "BYTEA")
    private byte[] photo;

    @Column(nullable = false)
    private boolean actif;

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
