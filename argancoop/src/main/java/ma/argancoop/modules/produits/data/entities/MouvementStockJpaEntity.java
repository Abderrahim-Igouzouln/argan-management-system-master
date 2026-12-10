package ma.argancoop.modules.produits.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "mouvements_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementStockJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "produit_id", nullable = false)
    private UUID produitId;

    @Column(length = 10, nullable = false)
    private String type;

    @Column(nullable = false)
    private int quantite;

    @Column(name = "stock_avant", nullable = false)
    private int stockAvant;

    @Column(name = "stock_apres", nullable = false)
    private int stockApres;

    @Column(length = 50)
    private String reference;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "cree_par")
    private UUID creePar;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
