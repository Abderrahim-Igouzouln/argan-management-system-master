package ma.argancoop.modules.inventaire.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "inventaires")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventaireJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String statut = "EN_COURS";

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "cree_par")
    private UUID creePar;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
