package ma.argancoop.modules.matieres.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "achats_matieres")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AchatMatiereJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "matiere_id", nullable = false)
    private UUID matiereId;

    @Column(name = "fournisseur_id")
    private UUID fournisseurId;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire", precision = 10, scale = 2, nullable = false)
    private BigDecimal prixUnitaire;

    @Column(name = "montant_total", precision = 10, scale = 2, nullable = false)
    private BigDecimal montantTotal;

    @Column(name = "date_achat", nullable = false)
    private LocalDate dateAchat;

    @Column(name = "numero_lot", length = 50)
    private String numeroLot;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
